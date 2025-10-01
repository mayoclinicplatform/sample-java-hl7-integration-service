package com.samplesolutiondev.sample_solution_dev.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.samplesolutiondev.sample_solution_dev.model.MessageMetadata;

@Repository
public interface MessageMetadataRepository extends JpaRepository<MessageMetadata, UUID> {
}