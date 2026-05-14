package com.patilroadwaysbackend.modals;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class Memo extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String date;
    @Column(unique = true)
    private String memoNumber;
    private Double totalMemoFreight;
    private Float commissionPercentage;
    private Double commissionAmount;
    private Double crossAmount;
    private Double biltyCharges;
    private Double otherCharges;
    private Double paidLrAmount;
    private Double TbbAmount;
    private Double loadingCharges;
    private Double grossAmount;
    private Double driverPaidAmount;
    private Double carryForwardAmount;
    private Double driverCommissionDiff;
    private Double netBalance;
    private Boolean isMemoLock = false;
    private Double driverImpact;

    @ManyToOne
    @JoinColumn(name = "driver_id")
    private AppUser appUser;

    @ManyToOne
    @JoinColumn(name = "truck_id")
    private Truck truck;

    @ManyToOne
    @JoinColumn(name = "driver_credit_id")
    private DriverCredit driverCredit;

    @ManyToMany
    @JoinTable(
            name = "memo_lr",
            joinColumns = @JoinColumn(name = "memo_id"),
            inverseJoinColumns = @JoinColumn(name = "lr_id")
    )
    private List<LrInformation> lrInformationList = new ArrayList<>();
}
