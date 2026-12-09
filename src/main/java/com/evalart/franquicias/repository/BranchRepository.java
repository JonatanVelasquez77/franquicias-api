package com.evalart.franquicias.repository;

import com.evalart.franquicias.domain.Branch;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BranchRepository extends JpaRepository<Branch, Long> {
}
