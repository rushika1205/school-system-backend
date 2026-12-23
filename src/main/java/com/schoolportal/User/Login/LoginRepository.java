package com.schoolportal.User.Login;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface LoginRepository  extends MongoRepository<Login,String>{

    Optional <Login> findByEmail(String Email);

    Boolean existsByEmail(String email);

}
