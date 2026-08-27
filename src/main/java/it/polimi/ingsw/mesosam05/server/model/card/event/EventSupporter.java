package it.polimi.ingsw.mesosam05.server.model.card.event;

import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.EventType;

/**
 * A data transfer object used for loading and deserializing event card configurations
 * from external source files.
 */
public class EventSupporter { //DTO
    private int priority;
    private EventType event;
    private Era era;
    private String id;

    /**
     * Default constructor for serialization and deserialization purposes.
     */
    public EventSupporter(){

    }

    /**
     * Constructs a new EventSupporter with the specified attributes.
     *
     * @param era      The era this event belongs to.
     * @param event    The type of the event.
     * @param priority The priority value of the event.
     * @param id       The unique identifier for the event.
     */
    public EventSupporter(Era era, EventType event, int priority, String id) {
        this.priority = priority;
        this.event = event;
        this.era = era;
        this.id = id;
    }

    /**
     * Retrieves the priority of the event.
     *
     * @return The priority as an integer.
     */
    public int getPriority() {
        return priority;
    }

    /**
     * Retrieves the type of the event.
     *
     * @return The {@link EventType} of the event.
     */
    public EventType getEvent() {
        return event;
    }

    /**
     * Retrieves the era of the event.
     *
     * @return The {@link Era} of the event.
     */
    public Era getEra() {
        return era;
    }

    /**
     * Retrieves the unique identifier of the event.
     *
     * @return The string ID.
     */
    public String getId() {
        return id;
    }

    /**
     * Sets the type of the event.
     *
     * @param event The {@link EventType} to set.
     */
    public void setEvent(EventType event) {
        this.event = event;
    }

    /**
     * Sets the era of the event.
     *
     * @param era The {@link Era} to set.
     */
    public void setEra(Era era) {
        this.era = era;
    }

    /**
     * Sets the priority of the event.
     *
     * @param priority The priority to set.
     */
    public void setPriority(int priority) {
        this.priority = priority;
    }

    /**
     * Sets the unique identifier of the event.
     *
     * @param id The string ID to set.
     */
    public void setId(String id) {
        this.id = id;
    }
}