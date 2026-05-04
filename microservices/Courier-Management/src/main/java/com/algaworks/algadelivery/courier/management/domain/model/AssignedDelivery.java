package com.algaworks.algadelivery.courier.management.domain.model;


import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter(AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class AssignedDelivery {
    @EqualsAndHashCode.Include
    private UUID id;

    private OffsetDateTime assignedAt;


    private static AssignedDelivery pending(UUID deliveryId){
        AssignedDelivery delivery = new AssignedDelivery();

        delivery.setId(deliveryId);
        delivery.setAssignedAt(OffsetDateTime.now());
         return delivery;
    }
}
