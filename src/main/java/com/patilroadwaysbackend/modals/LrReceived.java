package com.patilroadwaysbackend.modals;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class LrReceived {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String receivedDate;
    private String signedLrPhoto;
    private String LrLuggagePhoto;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "lr_id")
    private LrInformation lrInformation;
    @ManyToOne
    private AppUser driver;
}
