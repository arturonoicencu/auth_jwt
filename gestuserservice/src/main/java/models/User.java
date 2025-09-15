package models;

import java.util.List;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.Data;
import jakarta.persistence.Id;

@Document(collection = "utenti")
@Data
public class User {

	@Id
	private String id;
	
	@Indexed(unique=true)
	private String userId;
	
	private String password;
	
	private String attivo = "Si";

	private List<String> ruoli;
}
