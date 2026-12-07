package com.ecoembes.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecoembes.domain.Dumpster;

public interface IDumpsterRepository extends JpaRepository<Dumpster, String> {

    @Override
    List<Dumpster> findAll();

	List<Dumpster> findByPostalCode(String postalCode);

}
