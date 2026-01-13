package com.muiyurocodes.SecurityApplication.SecurityApplications.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int active_session_count;
    
    private int session_limit;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

}
