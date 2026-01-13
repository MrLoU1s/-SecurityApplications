package com.muiyurocodes.SecurityApplication.SecurityApplications.filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Set;

@Slf4j
@Component
public class LoggingFilter extends OncePerRequestFilter {

    //keeps logs small by capping bodies, preventing log bloat(esp Images and PDF, can make it unreadable )
    public static final int MAX_PAYLOAD_LENGTH = 10_000;

    //if a request starts with any of these prefixes, the filter will not log it.
    private static final Set<String> SKIP_PREFIXES  = Set.of(
            "/actuator/health", "/css/", "/js/" , "/images/", "/webjars/"
    );

    //defines headers which should be hidden in logs, to ensure that instead of logging their real values, the filter replaces them with ***masked***
    private static final Set<String> SENSITIVE_HEADERS = Set.of(
            HttpHeaders.AUTHORIZATION, "X-Api-Key", "X-Auth-Token", "Cookie", "Set-Cookie"
    );

    //if return true, Spring will skip running this filter for that request(no logging)
    protected  boolean shouldNotFilter(HttpServletRequest request) throws  ServletException{
        String path = request.getRequestURI();
        return SKIP_PREFIXES.stream().anyMatch(path::startsWith);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        //wrapping request/response so that we can read bodies AFTER the chain
        //intercepts everything written to the response, stores a copy in buffer, and forwards it to the actual client output stream.
        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        //capture response time -provides the current time in nanoseconds(in order to know how long a request took from entry to exit of the application)
        //help detect performance regression
        long startNs = System.nanoTime();

        try{
            //Proceed down the chain
            filterChain.doFilter(wrappedRequest, wrappedResponse);
        }finally{
            //total time taken for the response/request time
            long tookMs = (System.nanoTime() - startNs)/1_000_000;

            //log the request after the filter chain so that the body is cached even for POST/PUT
            logRequest(wrappedRequest);

            //log response
            //wrappedResponse - cached copy of the body, but it doesn’t automatically push it out again after you’ve read it.
            logResponse(wrappedRequest, wrappedResponse, tookMs);
            //copies the cached content into the real response output stream, so that the client can receive it.
            //without this, the client will receive an empty response because you intercepted but never passed
            wrappedResponse.copyBodyToResponse();
        }
    }

    //Request Logging
    private void  logRequest(ContentCachingRequestWrapper requestWrapper){
        //Used to know what type of action is being performed
        //Gets the HTTP method(GET,POST,PUT,DELETE)
        String method = requestWrapper.getMethod();
        //gets the path of the request(/posts/123)
        String uri = requestWrapper.getRequestURI();
        //gets everything after the ? in the URL e.g., page=2&sort=asc
        String query = requestWrapper.getQueryString();
        //if there is no query just use the URI.
        //if there is a query, concatenate URI + ? + query
        String fullPath =  query == null ? uri: uri+ "?" +query;
        //call a helper that loops through all requests headers like Content-Type, Authorization and returns them in a readable string
        //masks sensitive headers so you do not log JWT tokens, cookies, e.t.c.,
        String headers = formatHeaders(requestWrapper);

        //calls a helper method that reads the cached request body from ContentCachingRequestWrapper
        //this ensures, you can log the JSON/XML/text body safely, without interfering with normal processing
        String body = readRequestBody(requestWrapper);

        //return body if present
        if(body.isBlank()){
            log.info("{} {} | headers = {{ {} }}", method, fullPath, headers);
        }else{
            log.info("{} {} | headers={{ {} }} | body={}", method, fullPath, headers, body);
        }
    }

    //Response logging
    public void logResponse(ContentCachingRequestWrapper requestWrapper, ContentCachingResponseWrapper responseWrapper, long tookMs){
        int status = responseWrapper.getStatus();
        String headers = formatHeaders(responseWrapper);
        String body = readResponseBody(responseWrapper);

        //collects status, headers, response and duration of response
        if (body.isBlank()) {
            log.info("⬅️  {} {} -> {} ({} ms) | headers={{ {} }}",
                    requestWrapper.getMethod(),
                    requestWrapper.getRequestURI(),
                    status, tookMs, headers);
        } else {
            log.info("⬅️  {} {} -> {} ({} ms) | headers={{ {} }} | body={}",
                    requestWrapper.getMethod(),
                    requestWrapper.getRequestURI(),
                    status, tookMs, headers, body);
        }
    }

    //---------------helper methods--------------------
    //reading bodies safely
    private String readRequestBody(ContentCachingRequestWrapper requestWrapper){
        //pulls cached bytes, if no bytes returns empty
        byte[] buf = requestWrapper.getContentAsByteArray();
        if(buf.length == 0 )return "";

        //Do not log binary content
        String contentType = requestWrapper.getContentType();
        if(contentType !=null && !isTextLike(contentType))return "[binary body ommited]";

        //respect max load-length
        int length = Math.min(buf.length, MAX_PAYLOAD_LENGTH);
        return new String (buf, 0 , length, getCharset(requestWrapper)).replaceAll("\\s+", " ").trim();
    }

    private String readResponseBody(ContentCachingResponseWrapper responseWrapper){
        //pulls cached bytes, if no bytes returns empty
        byte[] buf = responseWrapper.getContentAsByteArray();
        if(buf.length==0)return "";

        //Do not log binary content
        String contentType = responseWrapper.getContentType();
        if(contentType!=null && !isTextLike(contentType)) return "[binary body ommitted]";
        //respect max load-length
        int length = Math.min(buf.length,MAX_PAYLOAD_LENGTH);
        return new String(buf, 0, length, getCharset(responseWrapper)).replaceAll("\\s+"," ").trim();
    }


    //takes contentType and returns boolean value (true/false)
    private boolean isTextLike(String contentType) {
        //By parsing into MediaType it facilitates intelligent comparisons later
        try{
            MediaType mt = MediaType.parseMediaType(contentType);
            //checks if parsed media falls into JSON,XML, plain text , HTML or any other.
            return (MediaType.APPLICATION_JSON.includes(mt)
                    || MediaType.APPLICATION_XML.includes(mt)
                    || MediaType.TEXT_PLAIN.includes(mt)
                    || MediaType.TEXT_HTML.includes(mt)
                    || mt.getType().equalsIgnoreCase("text"));
        }catch (Exception e){
            //if the parse fails, better to treat as text, if it starts with text
            return contentType !=null && contentType.startsWith("text/");
        }
    }

    //charset has been used for default encoding.
    private Charset getCharset(HttpServletRequest request){
        return request.getCharacterEncoding()!=null
                ?Charset.forName(request.getCharacterEncoding())
                : StandardCharsets.UTF_8;
    }
    //charset has been used for default encoding.
    private Charset getCharset(HttpServletResponse response){
        return response.getCharacterEncoding()!=null
                ?Charset.forName(response.getCharacterEncoding())
                :StandardCharsets.UTF_8;
    }

    //iterates through every header in the HTTP request
    private String formatHeaders(HttpServletRequest request){
        //Efficient tool for constructing strings piece-by-piece i.e., writing down headers
        StringBuilder sb = new StringBuilder();
        //Gets a list of the header names, the Enumerator is basically an iterator through a list of items(in this case headers)
        Enumeration<String> names = request.getHeaderNames();
        //point of using Enumeration is to check for the 
        if(names == null) return "";
        for(String name: Collections.list(names)){
            //masks any headers deemed sensitive i.e., Authorization or Cookie
            String value = maskIfSensitive(name, request.getHeader(name));
            //formats the headers into a readable string  "name=value"
            sb.append(name).append("=").append(value).append(", ");
        }
        //cleans up the final output
        return trimComma(sb.toString());
    }

    private String formatHeaders(HttpServletResponse response){
        StringBuilder sb = new StringBuilder();
        //getHeaderNames() return a Collection<String> so no need for Enumeration
        for(String name : response.getHeaderNames()){
            String value = maskIfSensitive(name, response.getHeader(name));
            //formats the header into a readable string.
            sb.append(name).append("=").append(value).append(", ");
        }
        return trimComma(sb.toString());
    }

    private String maskIfSensitive(String name, String header) {
        //checks if header is null
        if(name==null)return header;
        //trims header name to remove any white space
        String n = name.trim();
        //returns masked string if, header is among the "SENSITIVE_HEADERS"
        if(SENSITIVE_HEADERS.stream().anyMatch(h->h.equalsIgnoreCase(n))){
            return "***masked***";
        }
        return header;
    }

    //cleans up the code output by removing the commas at the end of the strings
    private String trimComma(String string) {
        return string.endsWith(", ")? string.substring(0, string.length() -2 ): string;
    }
}
