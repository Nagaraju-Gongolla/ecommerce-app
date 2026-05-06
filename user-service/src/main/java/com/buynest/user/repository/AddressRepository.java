package com.buynest.user.repository;

import com.buynest.user.entity.Address;
import com.buynest.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, String> {
    List<Address> findByUser(User user);
    List<Address> findByUserUserId(String userId);
    Optional<Address> findByUserAndIsDefaultTrue(User user);
}
