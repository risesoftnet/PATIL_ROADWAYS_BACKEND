package com.patilroadwaysbackend.modals;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class LrItems extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private Integer quantity;
    private String weight;
    private Double freightRate;


    @ManyToOne
    @JoinColumn(name = "lr_id")
    private LrInformation lrInformation;

    @ManyToOne
    @JoinColumn(name = "item_id")
    private Item item;
}
