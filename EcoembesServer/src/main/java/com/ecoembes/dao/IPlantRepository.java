package com.ecoembes.dao;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ecoembes.domain.Plant;

public interface IPlantRepository extends JpaRepository<Plant, String> {

    @Override
    List<Plant> findAll();

}
