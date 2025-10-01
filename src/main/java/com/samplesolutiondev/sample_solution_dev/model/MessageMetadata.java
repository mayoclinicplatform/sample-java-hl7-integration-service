package com.samplesolutiondev.sample_solution_dev.model;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import com.vladmihalcea.hibernate.type.json.JsonType;

import org.hibernate.annotations.Type;

import com.samplesolutiondev.sample_solution_dev.utility.TimeBasedUuid;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity(name = "message_metadata")
@AllArgsConstructor
@NoArgsConstructor
public class MessageMetadata {
    @Id
    @TimeBasedUuid
    private UUID id;

    @Column(name = "message_id")
    private String messageId;

    @Column(name = "publish_time")
    private Instant publishTime;

    @Column(name = "ack_time")
    private Instant ackTime;

    @Column(name = "subscription_name")
    private String subscriptionName;

    @Column(name = "attributes", columnDefinition = "jsonb")
    @Type(JsonType.class)
    private Map<String, String> attributes;
}
