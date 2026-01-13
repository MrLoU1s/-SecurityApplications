package com.muiyurocodes.SecurityApplication.SecurityApplications.services;

import com.muiyurocodes.SecurityApplication.SecurityApplications.dto.SessionRequestDto;
import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.Session;
import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.SubscriptionEntity;
import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.User;
import com.muiyurocodes.SecurityApplication.SecurityApplications.repositories.SessionRepository;
import com.muiyurocodes.SecurityApplication.SecurityApplications.repositories.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.web.authentication.session.SessionAuthenticationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@RequiredArgsConstructor
@Service
public class SessionService {

    private final SessionRepository sessionRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final UserService userService;

    //method 1: Created a new session
    //Before session creation, get a user and pass the refresh token
    public void generateNewSession(SessionRequestDto sessionRequestDto){
        User user = userService.getUserById(sessionRequestDto.getId());
        String refreshToken = sessionRequestDto.getRefreshToken();

        //returns list of sessions created by the user
        List<Session> userSessions = sessionRepository.findByUser(user);
        
        // Get the user's subscription to determine their session limit
        SubscriptionEntity subscription = getOrCreateSubscription(user);
        int sessionLimit = subscription.getSession_limit();
        
        //check is the sessions created exceed the session limit
        if(userSessions.size() >= sessionLimit){
            userSessions.sort(Comparator.comparing(Session::getLastUsedAt));

            //retrieve the first user session
            Session leastRecentlyUsedSession = userSessions.getFirst();
            //delete the leastRecentlyUsedSession
            sessionRepository.delete(leastRecentlyUsedSession);
            
            // Decrement active session count
            updateActiveSessionCount(subscription, -1);
        }
        //Create a new session
        Session newSession = Session.builder()
                .user(user)
                .refreshToken(refreshToken)
                .build();
        //Save the created session
        sessionRepository.save(newSession);
        
        // Increment active session count
        updateActiveSessionCount(subscription, 1);
    }

    //method 2: validates the Session
    public void validateSession(String refreshToken){
        //use the refresh token to check if there is a session inside the database
        Session session =  sessionRepository.findByRefreshToken(refreshToken)
                //throw a session authentication exception
                .orElseThrow(()-> new SessionAuthenticationException("Session Not Found for the Refresh Token"+refreshToken));
        //update the session
        session.setLastUsedAt(LocalDateTime.now());
        sessionRepository.save(session);


        //Suppose we found a session and we are still trying to validate
        //validateSesion is going to be called from the refresh API - therefore the lastUsedAt time will be updated everytime the session is used.

    }

    
    // method 3: delete the Session
    public  void deleteSession(String refreshToken){
        sessionRepository.findByRefreshToken(refreshToken)
                .ifPresent(session -> {
                    sessionRepository.delete(session);
                    SubscriptionEntity subscription = getOrCreateSubscription(session.getUser());
                    updateActiveSessionCount(subscription, -1);
                });
    }

    private SubscriptionEntity getOrCreateSubscription(User user) {
        return subscriptionRepository.findByUser(user)
                .orElseGet(() -> {
                    SubscriptionEntity newSub = new SubscriptionEntity();
                    newSub.setUser(user);
                    newSub.setActive_session_count(0);
                    newSub.setSession_limit(1); // Default limit if none exists
                    return subscriptionRepository.save(newSub);
                });
    }

    private void updateActiveSessionCount(SubscriptionEntity subscription, int change) {
        int newCount = subscription.getActive_session_count() + change;
        if (newCount < 0) newCount = 0;
        
        subscription.setActive_session_count(newCount);
        subscriptionRepository.save(subscription);
    }

}
