package repos;

import org.springframework.data.mongodb.repository.MongoRepository;

import models.User;

public interface UserRepo extends MongoRepository<User,String>{
	public User findByUserId(String userId);
}
