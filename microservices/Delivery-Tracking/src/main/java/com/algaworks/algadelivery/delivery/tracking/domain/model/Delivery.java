package com.algaworks.algadelivery.delivery.tracking.domain.model;

import com.algaworks.algadelivery.delivery.tracking.domain.exception.DomainException;
import jakarta.persistence.Entity;
import lombok.*;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.*;

@NoArgsConstructor(access = AccessLevel.PACKAGE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Setter(AccessLevel.PRIVATE)
@Getter
public class Delivery {
    @EqualsAndHashCode.Include
    private UUID id;
    private UUID courierId;

    private OffsetDateTime placedAt;
    private OffsetDateTime assignedAt;
    private OffsetDateTime expectedDeliveryAt;
    private OffsetDateTime fulfilledAt;

    private BigDecimal distanceFee;
    private BigDecimal courierPayout;
    private BigDecimal totalCost;

    private Integer totalItems;

    @Setter(AccessLevel.PACKAGE)
    private DeliveryStatus status;

    private ContactPoint sender;
    private ContactPoint recipient;


    private List<Item> items = new ArrayList<>();

    public static Delivery draft(){
        Delivery delivery = new Delivery();

        delivery.setId(UUID.randomUUID());
        delivery.setStatus(DeliveryStatus.DRAFT);
        delivery.setTotalItems(0);
        delivery.setTotalCost(BigDecimal.ZERO);
        delivery.setCourierPayout(BigDecimal.ZERO);
        delivery.setDistanceFee(BigDecimal.ZERO);

        return delivery;

    }

    public UUID addItem(String name, int quantity){
        Item item = Item.brandNew(name,quantity);
        items.add(item);
        calculateTotalItems();

        return item.getId();
    }

    public void removeItem(UUID id){
        items.removeIf(item -> item.getId().equals(id));
        calculateTotalItems();
    }

    public void place(){
        verifyIfCanBePlaced();
        this.changeStatusTo(DeliveryStatus.WAITING_FOR_COURIER);
        this.setPlacedAt(OffsetDateTime.now());
    }

    public void pickUp(UUID courierId){
        this.setCourierId(courierId);
        this.changeStatusTo(DeliveryStatus.IN_TRANSIT);
        this.setAssignedAt(OffsetDateTime.now());
    }

    public void markAsDelivered(){
        this.changeStatusTo(DeliveryStatus.DELIVERY);
        this.setFulfilledAt(OffsetDateTime.now());
    }

    public void editPreparationDetails(PreparationDetails details){

        verifyIfCanBeEdited();

        setSender(details.getSender());
        setRecipient(details.getRecipient());
        setDistanceFee(details.getDistanceFee());
        setCourierPayout(details.getCourierPayout());


        setExpectedDeliveryAt(OffsetDateTime.now().plus(details.expectedDeliveryTime));
        setTotalCost(getDistanceFee().add(this.getCourierPayout()));
    }


    public void removeItems(){
        items.clear();
        calculateTotalItems();
    }

    private void changeStatusTo(DeliveryStatus newStatus){

        if (newStatus != null && this.getStatus().canNotChangeTo(newStatus)){
         throw new DomainException(
                 "Invalid status transition from " + this.getStatus() + " to " + newStatus
         );
        }
        this.setStatus(newStatus);
    }

    private void verifyIfCanBePlaced() {
        if(!IsFilled()){
            throw new DomainException();
        }

        if(!getStatus().equals(DeliveryStatus.DRAFT)){
            throw new DomainException();
        }
    }

    private boolean IsFilled() {
        return this.getSender() != null &&
                this.getRecipient() != null &&
                this.getTotalCost() != null;
    }

    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    private void calculateTotalItems(){
        int totalItems = getItems().stream().mapToInt(Item::getQuantity).sum();
        setTotalItems(totalItems);
    }

    private void verifyIfCanBeEdited() {
        if(!getStatus().equals(DeliveryStatus.DRAFT)){
            throw new DomainException();
        }
    }

    @Getter
    @AllArgsConstructor
    @Builder
    public static class PreparationDetails {
        private ContactPoint sender;
        private ContactPoint recipient;

        private BigDecimal distanceFee;
        private BigDecimal courierPayout;
        private Duration expectedDeliveryTime;
    }

}
