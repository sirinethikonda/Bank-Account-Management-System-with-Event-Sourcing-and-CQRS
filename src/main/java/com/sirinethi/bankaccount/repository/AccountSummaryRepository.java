package com.sirinethi.bankaccount.repository;

import com.sirinethi.bankaccount.model.projections.AccountSummaryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountSummaryRepository extends JpaRepository<AccountSummaryEntity, String> {
}
