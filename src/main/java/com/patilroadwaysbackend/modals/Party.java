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
public class Party extends BaseAuditableEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(unique = true)
    private String name;
    private String contact;
    private String address;
    private String partType;
    @Column(unique = true)
    private String partyCode;


    @OneToMany(cascade = CascadeType.ALL,mappedBy = "consignee")
    private List<LrInformation> consigneeLrInformation;

    @OneToMany(cascade = CascadeType.ALL,mappedBy = "consignor")
    private List<LrInformation> consignorLrInformation;
}
