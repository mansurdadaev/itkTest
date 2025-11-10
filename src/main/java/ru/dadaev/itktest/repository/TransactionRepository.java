package ru.dadaev.itktest.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.dadaev.itktest.entity.Transaction;

import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
}

