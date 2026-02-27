package com.sirinethi.bankaccount.repository;

import com.sirinethi.bankaccount.model.projections.TransactionHistoryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionHistoryRepository extends JpaRepository<TransactionHistoryEntity, String> {
    Page<TransactionHistoryEntity> findAllByAccountIdOrderByTimestampDesc(String accountId, Pageable pageable);
}
