package com.devteria.electric.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.devteria.electric.entity.Permission;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, String> {}
