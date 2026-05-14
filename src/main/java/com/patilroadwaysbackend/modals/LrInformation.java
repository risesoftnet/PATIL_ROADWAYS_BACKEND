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
public class LrInformation extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(unique = true)
    private String lrNumber;
    private String date;
    private String time;
    private Double labourCharges;
    private Double ItemsTotalAmount;
    private Double crossFreight;
    private String paymentMode;
    private Double grandTotal;
    private Boolean isLrAddedToMemo = false;
    private Boolean isLrDelivered = false;

    @ManyToOne
    @JoinColumn(name = "vehicle_id")
    private Truck vehicle;

    @ManyToOne
    @JoinColumn(name = "driver_id")
    private AppUser driver;

    @ManyToOne
    @JoinColumn(name = "consignee_id")
    private Party consignee;

    @ManyToOne
    @JoinColumn(name = "consignor_id")
    private Party consignor;

    @OneToMany(mappedBy = "lrInformation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LrItems> lrItems;

    @ManyToMany(mappedBy = "lrInformationList")
    private List<Memo> memos = new ArrayList<>();
}
