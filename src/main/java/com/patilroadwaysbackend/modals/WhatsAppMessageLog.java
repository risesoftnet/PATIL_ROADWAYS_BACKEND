package com.patilroadwaysbackend.modals;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "whatsapp_message_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WhatsAppMessageLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String phoneNumber;

    private String messageType; // TEMPLATE / TEXT / MEDIA

    @Column(length = 2000)
    private String payload;

    private String status; // SUCCESS / FAILED

    @Column(length = 2000)
    private String response;

    @Column(length = 2000)
    private String errorMessage;

    private LocalDateTime createdAt;
}
