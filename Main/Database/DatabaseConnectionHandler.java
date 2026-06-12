package Main.Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseConnectionHandler {
	private static final String ORACLE_URL = "jdbc:oracle:thin:@localhost:1522:stu";
	private static final String EXCEPTION_TAG = "[EXCEPTION]";
	private static final String WARNING_TAG = "[WARNING]";
	
	private static Connection db;
	
	public DatabaseConnectionHandler() {
		try {
			DriverManager.setLoginTimeout(10);
			db = DriverManager.getConnection(ORACLE_URL, "oracle", "1234");
			db.setAutoCommit(false);
			System.out.println("Connected successfully");
		} catch (SQLException e) {
			System.out.println(EXCEPTION_TAG + " " + e.getMessage());
		}
	}
	
	public void close() {
		try {
			if (db != null) {
				db.close();
			}
		} catch (SQLException e) {
			System.out.println(EXCEPTION_TAG + " " + e.getMessage());
		}
	}

	private static void rollbackConnection() {
		try  {
			db.rollback();	
		} catch (SQLException e) {
			System.out.println(EXCEPTION_TAG + " " + e.getMessage());
		}
	}

	public static boolean checkExist(String table, String column, String name) {
		try {
			String query = "SELECT COUNT(*) FROM " + table + " WHERE " + column + " = ?";
			
			PreparedStatement ps = db.prepareStatement(query);
			ps.setString(1, name);
			ResultSet rs = ps.executeQuery();
			rs.next();
			int count = rs.getInt(1);
			rs.close();
			ps.close();

			return count > 0;
		} catch (SQLException e) {
			System.out.println(EXCEPTION_TAG + " " + e.getMessage());
			rollbackConnection();
			return false;
		}
	}

	public static boolean checkPairExist(String table, String column1, String column2, String name1, String name2) {
		try {
			String query = "SELECT COUNT(*) FROM " + table + " WHERE " + column1 + " = ? AND " + column2 + " = ?";
			
			PreparedStatement ps = db.prepareStatement(query);
			ps.setString(1, name1);
			ps.setString(2, name2);
			ResultSet rs = ps.executeQuery();
			rs.next();
			int count = rs.getInt(1);
			rs.close();
			ps.close();

			return count > 0;
		} catch (SQLException e) {
			System.out.println(EXCEPTION_TAG + " " + e.getMessage());
			rollbackConnection();
			return false;
		}
	}

	public static void execute(String query, List<String> list) {
		try {
			PreparedStatement ps = db.prepareStatement(query);
			for (int i = 0; i < list.size(); i++) {
				ps.setString(i + 1, list.get(i));
			}
			ps.executeUpdate();
			db.commit();
			ps.close();
		} catch (SQLException e) {
			System.out.println(EXCEPTION_TAG + " " + e.getMessage());
			rollbackConnection();
		}
	}

	public static List<Map<String, String>> getData(String table, List<String> attributes) {
		List<Map<String, String>> result = new ArrayList<>();

		try {
			String query = "SELECT ";
			if (attributes == null) {
				query = query + "* FROM " + table;
			} else {
				query = query + String.join(", ", attributes) + " FROM " + table;
			}

			Statement stmt = db.createStatement();
			ResultSet rs = stmt.executeQuery(query);

			ResultSetMetaData md = rs.getMetaData();
			int count = md.getColumnCount();
	
			while (rs.next()) {
				Map<String, String> row = new HashMap<>();
				for (int i = 1; i <= count; i++) {
					String columnName = md.getColumnName(i);
					String value = rs.getString(i);

					if (columnName.equals("DOB") || columnName.equals("BUILTDATE") || columnName.equals("DISCOVERDATE")) {
						value = value.split(" ")[0];
					}

					row.put(columnName, value);
				}
				result.add(row);
			}
			rs.close();
			stmt.close();
		} catch (SQLException e) {
			System.out.println(EXCEPTION_TAG + " " + e.getMessage());
			rollbackConnection();
		}

		return result;
	}
	
	public static List<Map<String, String>> getData(String table, List<String> attributes, String where, String value) {
		List<Map<String, String>> result = new ArrayList<>();

		try {
			PreparedStatement ps = db.prepareStatement("SELECT " + String.join(", ", attributes) + " FROM " + table + " WHERE " + where + " = ?");
			ps.setString(1, value);
			ResultSet rs = ps.executeQuery();
	
			while (rs.next()) {
				Map<String, String> row = new HashMap<>();
				for (String att : attributes) {
					row.put(att, rs.getString(att));
				}
				result.add(row);
			}
			rs.close();
			ps.close();
		} catch (SQLException e) {
			System.out.println(EXCEPTION_TAG + " " + e.getMessage());
			rollbackConnection();
		}

		return result;
	}

	public static String check(String str, int len) {
		if (str.length() > len) {
			str = str.substring(0, len);
		}
		return str;
	}
    
	/**
     * Adds an ability to the dataset.
     *
     * @param name the name of the ability, must be 50 characters or less. Will be cut short otherwise.
     * @param description the description of the ability, must be 150 characters or less. Will be cut short otherwise.
     * @throws IllegalArgumentException if an ability with that name already exists
     */
	public static void addAbility(String name, String description) {
		if (name == null || description == null) {
			throw new IllegalArgumentException("Ability name or description cannot be null");
		}

		name = check(name, 50);
		description = check(description, 150);

		if (checkExist("Ability", "name", name)) {
			throw new IllegalArgumentException("Ability already exist");
		}

		execute("INSERT INTO Ability (name, description) VALUES (?, ?)", Arrays.asList(name, description));
    }

	/**
     * Deletes an ability from the dataset. If trying to delete something that doesn't exist, the dataset is not modified.
     * 
     * @param name the name of the ability
     * 
     */
    public static void deleteAbility(String name) {
		if (checkExist("Ability", "name", name)) {
			execute("DELETE FROM Invented WHERE ability_name = ?", Arrays.asList(name));
			execute("DELETE FROM Mastered WHERE ability_name = ?", Arrays.asList(name));
			execute("DELETE FROM Requires WHERE ability_name = ?", Arrays.asList(name));
			execute("DELETE FROM Ability WHERE name = ?", Arrays.asList(name));
		}
    }

	/**
     * Returns a list of abilities. Each element in the list will be a single ability, 
     * and each list element will have keys "name" and "description", which will give the attributes of each ability
     *
     * @return A list of abilities in the dataset, or an empty list if there are none.
     */
    public static List<Map<String, String>> getAbilities(List<String> attributes){
		return getData("Ability", attributes);
    }

	/**
     * Adds an ability-inventor pair to the dataset. Upon attempting to add a duplicate, the dataset is not modified.
     * 
     * @param abilityName the name of the ability
     * @param personName the name of the inventor (person)
     * @throws IllegalArgumentException if the ability or person is not in the database
     */
    public static void addAbilityPerson(String abilityName, String personName){
		if (!checkExist("Ability", "name", abilityName)) {
			throw new IllegalArgumentException("Ability does not exist");
		}

		if (!checkExist("Person", "name", personName)) {
			throw new IllegalArgumentException("Person does not exist");
		}

		if (!checkPairExist("Invented", "ability_name", "person_name", abilityName, personName)) {
			execute("INSERT INTO Invented (ability_name, person_name) VALUES (?, ?)", Arrays.asList(abilityName, personName));
		}
	}
    
	/**
     * Returns a list of people who invented this ability. Each element in the list will be an ability-person pair, 
     * and each list element will have keys "abilityName" and "personName", which will give the attributes of each pair.
     *
     * @param abilityName The ability for which we want the inventors of.
     * @return A list of ability-inventor pairs of a single ability, or an empty list if there is none.
     */
    public static List<Map<String, String>> getAbilityPerson(String abilityName, List<String> attributes){
		return getData("Invented", attributes, "ability_name", abilityName);
	}
    
	/**
     * Returns a list of abiltiies invented by this person. Each element in the list will be a person-ability pair, 
     * and each list element will have keys "personName" and "abilityName", which will give the attributes of each pair.
     * 
     * @param personName The name of the person we want inventions of.
     * @return A list of person-ability pairs of a single person, or an empty list if there is none.
     */
    public static List<Map<String, String>> getPersonAbility(String personName, List<String> attributes){
		return getData("Invented", attributes, "person_name", personName);
	}
    
	/**
     * Removes an ability-inventor pair from the dataset. If the pair does not exist, the dataset is not modified.
     * 
     * @param abilityName the name of the ability
     * @param personName the name of the inventor
     */
    public static void deleteAbilityPerson(String abilityName, String personName){
		if (checkPairExist("Invented", "ability_name", "person_name", abilityName, personName)) {
			execute("DELETE FROM Invented WHERE ability_name = ? AND person_name = ?", Arrays.asList(abilityName, personName));
		}
	}
    
	/**
     * Adds an ability-master pair to the dataset. Upon attempting to add a duplicate, the dataset is not modified.
     * 
     * @param abilityName the name of the ability
     * @param speciesName the name of the master species
     * @throws IllegalArgumentException if the ability or species is not in the database
     */
    public static void addAbilitySpecies(String abilityName, String speciesName){
		if (!checkExist("Ability", "name", abilityName)) {
			throw new IllegalArgumentException("Ability does not exist");
		}

		if (!checkExist("Species", "name", speciesName)) {
			throw new IllegalArgumentException("Species does not exist");
		}

		if (!checkPairExist("Mastered", "ability_name", "species_name", abilityName, speciesName)) {
			execute("INSERT INTO Mastered (ability_name, species_name) VALUES (?, ?)", Arrays.asList(abilityName, speciesName));
		}
	}
    
	/**
     * Returns a list of species who mastered this ability. Each element in the list will be an ability-species pair, 
     * and each list element will have keys "abilityName" and "speciesName", which will give the attributes of each pair.
     * 
     * @param abilityName The ability for which we want the master species of
     * @return A list of ability-master pairs of a single ability, or an empty list if there is none.
     */
    public static List<Map<String, String>> getAbilitySpecies(String abilityName, List<String> attributes){
		return getData("Mastered", attributes, "ability_name", abilityName);
	}
    
	/**
     * Returns a list of abilities this species has mastered. Each element in the list will be a species-ability pair,
     * and each list element will have keys "speciesName" and "abilityName", which will give the attributes of each pair.
     *
     * @param speciesName The name of the species we are considering
     * @return A list of species-ability pairs of a single species, or an empty list if there is none.
     */
    public static List<Map<String, String>> getSpeciesAbilities(String speciesName, List<String> attributes){
		return getData("Mastered", attributes, "species_name", speciesName);
	}
    
	/**
     * Removes an ability-master pair from the dataset. If the pair does not exist, the dataset is not modified.
     * 
     * @param abilityName the name of the ability
     * @param speciesName the name of the species
     */
    public static void deleteAbilitySpecies(String abilityName, String speciesName){
		if (checkPairExist("Mastered", "ability_name", "species_name", abilityName, speciesName)) {
			execute("DELETE FROM Mastered WHERE ability_name = ? AND species_name = ?", Arrays.asList(abilityName, speciesName));
		}
	}

	/**
     * Adds an ability-resource pair to the dataset. Upon attempting to add a duplicate, the dataset is not modified.
     * 
     * @param abilityName the name of the ability
     * @param resourceName the name of the resource
     * @throws IllegalArgumentException if the ability or resource is not in the database
     */
    public static void addAbilityResource(String abilityName, String resourceName){
		if (!checkExist("Ability", "name", abilityName)) {
			throw new IllegalArgumentException("Ability does not exist");
		}

		if (!checkExist("Resources", "name", resourceName)) {
			throw new IllegalArgumentException("Resource does not exist");
		}

		if (!checkPairExist("Requires", "ability_name", "resource_name", abilityName, resourceName)) {
			execute("INSERT INTO Requires (ability_name, resource_name) VALUES (?, ?)", Arrays.asList(abilityName, resourceName));
		}
	}
    
	/**
     * Returns a list of resources required by this ability. Each element in the list will be an ability-resource pair, 
     * and each list element will have keys "abilityName" and "resourceName", which will give the attributes of each pair.
     * 
     * @param abilityName The ability we are examining
     * @return A list of ability-resource pairs of a single ability, or an empty list if there is none.
     */
    public static List<Map<String, String>> getAbilityResources(String abilityName, List<String> attributes){
		return getData("Requires", attributes, "ability_name", abilityName);
	}
    
	/**
     * Removes an ability-resource pair from the dataset. If the pair does not exist, the dataset is not modified.
     * 
     * @param abilityName the name of the ability
     * @param resourceName the name of the resource
     */
    public static void deleteAbilityResource(String abilityName, String resourceName){
		if (checkPairExist("Requires", "ability_name", "resource_name", abilityName, resourceName)) {
			execute("DELETE FROM Requires WHERE ability_name = ? AND resource_name = ?", Arrays.asList(abilityName, resourceName));
		}
	}	

	/**
     * Adds a person to the dataset.
     * 
     * @param name the name of the person, must be 50 characters or less. Will be cut short otherwise.
     * @param occupation the occupation of the person, must be 50 characters or less. Will be cut short otherwise.
     * @param dob the date of birth of the person.
     * @param species the species of the person. Must be a species that exists in the dataset.
     * @throws IllegalArgumentException if a person with that name already exists, or the species is invalid, or if the occupation-species pair is invalid.
    */
    public static void addPerson(String name, String occupation, LocalDate dob, String species){
		if (name == null || occupation == null || dob == null || species == null) {
			throw new IllegalArgumentException("Person name, occupation, dob, or species cannot be null");
		}

		name = check(name, 50);
		occupation = check(occupation, 150);

		if (checkExist("Person", "name", name)) {
			throw new IllegalArgumentException("Person already exist");
		}

		if (!checkExist("Species", "name", species)) {
			throw new IllegalArgumentException("Species does not exist");
		}

		try {
			PreparedStatement ps = db.prepareStatement("INSERT INTO Person (name, occupation, dob, species_name) VALUES (?, ?, ?, ?)");
			ps.setString(1, name);
			ps.setString(2, occupation);
			ps.setDate(3, java.sql.Date.valueOf(dob));
			ps.setString(4, species);
			ps.executeUpdate();
			db.commit();
			ps.close();
		} catch (SQLException e) {
			System.out.println(EXCEPTION_TAG + " " + e.getMessage());
			rollbackConnection();
		}
    }
    
	/**
     * Deletes a person from the dataset. If trying to delete something that doesn't exist, the dataset is not modified.
     * 
     * @param name the name of the person
     * 
     */
    public static void deletePerson(String name) {
		if (checkExist("Person", "name", name)) {
			System.out.println(name);
			execute("DELETE FROM Person WHERE name = ?", Arrays.asList(name));
		}
    }
   
	/**
     * Returns a list of people. Each element in the list will be a single person, 
     * and each list element will have keys "name", "occupation", "dob" and "species", which will give the attributes of each person.
     *  "dob" will be a string strucutred like yyyy-mm-dd
     * 
     * @return A list of people in the dataset, or an empty list if there are none. 
     */
    public static List<Map<String, String>> getPeople(List<String> attributes) {
		return getData("Person", attributes);
	}
    
	/**
     * Adds a species to the dataset.
     * 
     * @param name the name of the species, must be 50 characters or less. Will be cut short otherwise.
     * @throws IllegalArgumentException if the species already exists
     */
    public static void addSpecies(String name){
		if (name == null) {
			throw new IllegalArgumentException("Species name cannot be null");
		}

		name = check(name, 50);

		if (checkExist("Species", "name", name)) {
			throw new IllegalArgumentException("Species already exist");
		}

		execute("INSERT INTO Species (name) VALUES (?)", Arrays.asList(name));
    }

	/**
     * Deletes a species from the dataset. If trying to delete something that doesn't exist, the dataset is not modified.
     * 
     * @param name the name of the species
     * 
     */
    public static void deleteSpecies(String name) {
		if (checkExist("Species", "name", name)) {
			execute("DELETE FROM Species WHERE name = ?", Arrays.asList(name));
		}
    }
    
	/**
     * Returns a list of species. Each element in the list will be a single species, 
     * and each list element will have key "name" which will give the attributes of that species.
     * 
     * @return A list of species in the dataset, or an empty list if there are none
     */
    public static List<Map<String, String>> getSpecies(){
		return getData("Species", null);
	}
    
	/**
     * Returns a list of resource this species loves. Each element in the list will be a species-resource pair, 
     * and each list element will have keys "speciesName" and "resourceName", which will give the attributes of each pair.
     * 
     * @param speciesName The name of the species we are considering
     * @return A list of species-resource pairs of a single species, or an empty list if there is none.
     */
    public static List<Map<String, String>> getSpeciesResources(String speciesName, List<String> attributes){
		return getData("Loves", attributes, "species_name", speciesName);
	}
    
	 /**
     * Returns a list of people that are this species. Each element in the list will be a species-person pair, 
     * and each list element will have keys "speciesName" and "personName", which will give the attributes of each pair.
     * 
     * @param speciesName The name of the species we are considering
     * @return A list of species-person pairs of a single species, or an empty list if there is none.
     */
    public static List<Map<String, String>> getSpeciesPerson(String speciesName, List<String> attributes){
		return getData("Person", attributes, "species_name", speciesName);
	}
    
	/**
     * Adds an occupation-master pair to the dataset. Upon attempting to add a duplicate, the dataset is not modified.
     * 
     * @param occupationName the name of the occupation
     * @param speciesName the name of the master species
     * @throws IllegalArgumentException if the occupation is in the dataset but assigned to another species
     */
    public static void addOccupationSpecies(String occupationName, String speciesName){
		// if (!checkPairExist("Occupation", "occupation_name", "species_name", occupationName, speciesName)) {
		// 	execute("INSERT INTO Occupation WHERE occupation_name = ? AND species_name = ?", Arrays.asList(occupationName, speciesName));
		// }
	}
    
	/**
     * Removes an occupation-master pair from the dataset. If the pair does not exist, the dataset is not modified.
     * 
     * @param occupationName the name of the occupation
     * @param speciesName the name of the species
     */
    public static void deleteOccupationSpecies(String occupationName, String speciesName){
		// if (checkPairExist("Occupation", "occupation_name", "species_name", occupationName, speciesName)) {
		// 	execute("DELETE FROM Occupation WHERE occupation_name = ? AND species_name = ?", Arrays.asList(occupationName, speciesName));
		// }
	}

	/**
     * Returns a list of countries that this species lives in. Each element in the list will be a species-country pair, 
     * and each list element will have keys "speciesName" and "countryName", which will give the attributes of each pair.
     * 
     * @param speciesName The name of the species we are considering
     * @return A list of species-country pairs of a single species, or an empty list if there is none.
     */
    public static List<Map<String, String>> getSpeciesCountry(String speciesName, List<String> attributes){
		return getData("LivesIn", attributes, "species_name", speciesName);
	}
    
	/**
     * Returns a list of occupations that this species performs. Each element in the list will be a species-occupation pair, 
     * and each list element will have keys "speciesName" and "occupationName", which will give the attributes of each pair.
     * 
     * @param speciesName The name of the species we are considering
     * @return A list of species-occupation pairs of a single species, or an empty list if there is none.
     */
    public static List<Map<String, String>> getSpeciesOccupations(String speciesName, List<String> attributes){
		return getData("Person", Arrays.asList("occupation"), "species_name", speciesName);
	}
    
	/**
     * Returns the name of the species that can perform that occuaption
     * 
     * @param occupationName The name of the occupation we are considering
     * @return The name of the species that can perform it
     */
    public static String getOccupationSpecies(String occupationName) {
		List<Map<String, String>> result = getData("Person", Arrays.asList("species_name"), "occupation_name", occupationName);
		if (result.isEmpty()) {
			return null;
		}
		return result.get(0).get("species_name");
	}
    
	/**
     * Adds a resource to the dataset.
     * 
     * @param name the name of the resource, must be 50 characters or less. Will be cut short otherwise.
     * @param description the description of the resource, must be 150 characters or less. Will be cut short otherwise.
     * @throws IllegalArgumentException if a resource with that name already exists.
     */
    public static void addResource(String name, String description){
		if (name == null || description == null) {
			throw new IllegalArgumentException("Resource name or description cannot be null");
		}

		name = check(name, 50);
		description = check(description, 150);

		if (checkExist("Resources", "name", name)) {
			throw new IllegalArgumentException("Resource already exist");
		}

		execute("INSERT INTO Resources (name, description) VALUES (?, ?)", Arrays.asList(name, description));
    }
  
	/**
     * Deletes a resource from the dataset. If trying to delete something that doesn't exist, the dataset is not modified.
     * 
     * @param name the name of the resource
     * 
     */
    public static void deleteResource(String name) {
		if (checkExist("Resources", "name", name)) {
			execute("DELETE FROM Loves WHERE resource_name = ?", Arrays.asList(name));
			execute("DELETE FROM Requires WHERE resource_name = ?", Arrays.asList(name));
			execute("DELETE FROM Resources WHERE name = ?", Arrays.asList(name));
		}
    } 

	/**
     * Returns a list of species that love this resource. Each element in the list will be a resources-species pair, 
     * and each list element will have keys "resourceName" and "speciesName", which will give the attributes of each pair.
     *
     * @param resourceName The name of the resource we are considering
     * @return A list of resource-species pairs of a single resource, or an empty list if there is none.
     */
    public static List<Map<String, String>> getResourceSpecies(String resourceName, List<String> attributes){
		return getData("Loves", attributes, "resource_name", resourceName);
	}
    
	/**
     * Returns a list of countries that contain this resource. Each element in the list will be a resources-country pair, 
     * and each list element will have keys "resourceName" and "countryName", which will give the attributes of each pair.
     * 
     * @param resourceName The name of the resource we are considering
     * @return A list of resource-country pairs of a single resource, or an empty list if there is none.
     */
    public static List<Map<String, String>> getResourceCountry(String resourceName, List<String> attributes){
		return getData("HasResource", attributes, "resource_name", resourceName);
	}
    
	/**
     * Returns a list of abilities that this resource enables. Each element in the list will be a resources-ability pair, 
     * and each list element will have keys "resourceName" and "abilityName", which will give the attributes of each pair.
     * 
     * @param resourceName The name of the resource we are considering
     * @return A list of resource-ability pairs of a single resource, or an empty list if there is none.
     */
    public static List<Map<String, String>> getResourceAbilities(String resourceName, List<String> attributes){
		return getData("Requires", attributes, "resource_name", resourceName);
	}
    
	/**
     * Returns a list of resources. Each element in the list will be a single resource, 
     * and each list element will have keys "name" and "description", which will give the attributes of that resource.
     *
     * @return A list of resources in the dataset, or an empty list if there are none
    */
    public static List<Map<String, String>> getResources(List<String> attributes){
		return getData("Resources", attributes);
	}
    
	 /**
     * Adds an resource-species pair to the dataset. Upon attempting to add a duplicate, the dataset is not modified.
     * 
     * @param resourceName the name of the resource
     * @param speciesName the name of the species
     */
    public static void addResourceSpecies(String resourceName, String speciesName){
		if (!checkPairExist("Loves", "resource_name", "species_name", resourceName, speciesName)) {
			execute("INSERT INTO Loves (resource_name, species_name) VALUES (?, ?)", Arrays.asList(resourceName, speciesName));
		}
	}
    
	/**
     * Removes an resource-species pair from the dataset. If the pair does not exist, the dataset is not modified.
     * 
     * @param resourceName the name of the resource
     * @param speciesName the name of the species
     */
    public static void deleteResourceSpecies(String resourceName, String speciesName){
		if (checkPairExist("Loves", "resource_name", "species_name", resourceName, speciesName)) {
			execute("DELETE FROM Loves WHERE resource_name = ? AND species_name = ?", Arrays.asList(resourceName, speciesName));
		}
	}
    
	/**
     * Adds a historicalEvent to the dataset
     * 
     * @param name the name of the event, must be 50 characters or less. Will be cut short otherwise.
     * @param description the description of the event, must be 150 characters or less. Will be cut short otherwise.
     * @throws IllegalArgumentException if an event with that name already exists.
     */
    public static void addEvent(String name, String description){
		if (name == null || description == null) {
			throw new IllegalArgumentException("Event name or description cannot be null");
		}

		name = check(name, 50);
		description = check(description, 150);

		if (checkExist("Event", "name", name)) {
			throw new IllegalArgumentException("Event already exist");
		}

		execute("INSERT INTO Event (name, description) VALUES (?, ?)", Arrays.asList(name, description));
    }

	/**
     * Deletes an event from the dataset. If trying to delete something that doesn't exist, the dataset is not modified.
     * 
     * @param name the name of the event
     * 
     */
    public static void deleteEvent(String name) {
		if (checkExist("Event", "name", name)) {
			execute("DELETE FROM InvolvesEvent WHERE event_name = ?", Arrays.asList(name));
			execute("DELETE FROM Event WHERE name = ?", Arrays.asList(name));
		}
    }

	/**
     * Returns a list of historical events. Each element in the list will be a single event, 
     * and each list element will have keys "name" and "description", which will give the attributes of that event.
     * 
     * @return A list of historical events in the dataset, or an empty list if there are none
    */
    public static List<Map<String, String>> getEvents(List<String> attributes){
		return getData("Event", attributes);
	}
    
	/**
     * Returns a list of people that this event involves. Each element in the list will be an event-person pair, 
     * and each list element will have keys "eventName" and "personName", which will give the attributes of each pair.
     * 
     * @param eventName The name of the event we are considering    
     * @return A list of historicalEvent-people pairs of a single historicalEvent, or an empty list if there is none.
     */
    public static List<Map<String, String>> getEventPeople(String eventName, List<String> attributes){
		return getData("InvolvesEvent", attributes, "event_name", eventName);
	}
    
	/**
     * Returns a list of countries that this event occured in. Each element in the list will be an event-country pair, 
     * and each list element will have keys "eventName" and "countryName", which will give the attributes of each pair.
     * 
     * @param eventName The name of the event we are considering
     * @return A list of historicalEvent-country pairs of a single country, or an empty list if there is none.
     */
    public static List<Map<String, String>> getEventCountries(String eventName, List<String> attributes){
		return getData("InvolvesCountry", attributes, "event_name", eventName);
	}
    
	/**
     * Adds a historicalEvent-person pair to the dataset. Upon attempting to add a duplicate, the dataset is not modified.
     * 
     * @param eventName the name of the historicalEvent
     * @param personName the name of the person
     */
    public static void addEventPeople(String eventName, String personName){
		if (!checkExist("Event", "name", eventName)) {
			throw new IllegalArgumentException("Event does not exist");
		}

		if (!checkExist("Person", "name", personName)) {
			throw new IllegalArgumentException("Person does not exist");
		}

		if (!checkPairExist("InvolvesEvent", "event_name", "person_name", eventName, personName)) {
			execute("INSERT INTO InvolvesEvent (event_name, person_name) VALUES (?, ?)", Arrays.asList(eventName, personName));
		}
	}
    
	/**
     * Returns a list of events this person was involved in. Each element in the list will be a person-historicalEvent pair, 
     * and each list element will have keys "personName" and "eventName", which will give the attributes of each pair.
     *
     * @param personName The name of the person we are considering
     * @return A list of person-historicalEvent pairs of a single person, or an empty list if there is none.
     */
    public static List<Map<String, String>> getPersonEvents(String personName, List<String> attributes){
		return getData("InvolvesEvent", attributes, "person_name", personName);
	}
    
	/**
     * Removes a historicalEvent-person pair from the dataset. If the pair does not exist, the dataset is not modified.
     * 
     * @param eventname the name of the historicalEvent
     * @param personName the name of the person
     */
    public static void deleteEventPeople(String eventName, String personName){
		if (checkPairExist("InvolvesEvent", "event_name", "person_name", eventName, personName)) {
			execute("DELETE FROM InvolvesEvent WHERE event_name = ? AND person_name = ?", Arrays.asList(eventName, personName));
		}
	}
    
	/**
     * Adds a country to the dataset.
     * 
     * @param name the name of the country, must be 50 characters or less. Will be cut short otherwise.
     * @param capital the capital of the country.
     * @param capitalLocation the location of the country's capital. Must be a location that is NOT inside another country.
     * @throws IllegalArgumentException if a country with that name already exists, or the capitalLocation is a location in another country.
     */
    public static void addCountry(String name, String capital, String capitalLocation){
		if (name == null) {
			throw new IllegalArgumentException("Country name cannot be null");
		}

		name = check(name, 50);

		if (checkExist("Country", "name", name)) {
			throw new IllegalArgumentException("Country already exist");
		} else {
			execute("INSERT INTO Country (name, capital, location) VALUES (?, ?, ?)", Arrays.asList(name, capital, capitalLocation));
		}
    }

	/**
     * Deletes a country from the dataset. If trying to delete something that doesn't exist, the dataset is not modified.
     * 
     * @param name the name of the country
     * 
     */
    public static void deleteCountry(String name) {
		if (checkExist("Country", "name", name)) {
			execute("DELETE FROM City WHERE country_name = ?", Arrays.asList(name));
			execute("DELETE FROM CountryInCity WHERE country_name = ?", Arrays.asList(name));
			execute("DELETE FROM Country WHERE name = ?", Arrays.asList(name));
		}
    }

	/**
     * Returns a list of countries. Each element in the list will be a single country, 
     * and each list element will have keys "name", "capital", and "capitalLocation", which will give the attributes of that Country.
     * 
     * @return A list of countries in the dataset, or an empty list if there are none
     */
    public static List<Map<String, String>> getCountries(List<String> attributes){
		return getData("Country", attributes);
	}
    
	/**
     * Returns a list of locations that this country contains. Each element in the list will be an country-location pair, 
     * and each list element will have keys "countryName" and "locationName", which will give the attributes of each pair.
     * 
     * @param countryName The name of the country we are considering
     * @return A list of country-location pairs of a single country, or an empty list if there is none.
     */
    public static List<Map<String, String>> getCountryLocations(String countryName, List<String> attributes){
		return getData("City", attributes, "country_name", countryName);
	}

	/**
     * Returns the name of the country a location is in
     * 
     * @param locationName The name of the location we are considering
     * @return The name of the country the location is in
     */
    public static String getLocationCountry(String locationName){
		return getData("Country", Arrays.asList("name"), "location", locationName).get(0).get("name");
	}

    /**
     * Adds a country-location pair to the dataset. Upon attempting to add a duplicate, the dataset is not modified.
     * 
     * @param countryName the name of the country
     * @param locationName the name of the person
     */
    public static void addCountryLocation(String countryName, String locationName){
		// if (!checkPairExist("Country", "name", "location", countryName, locationName)) {
		// 	execute("INSERT INTO Country (name, location) VALUES (?, ?)", Arrays.asList(countryName, locationName));
		// }
	}
    
	/**
     * Removes a country-location pair from the dataset. If the pair does not exist, the dataset is not modified.
     * 
     * @param countryName the name of the country
     * @param locationName the name of the person
     */
    public static void deleteCountryLocation(String countryName, String locationName){
		if (checkPairExist("Country", "name", "location", countryName, locationName)) {
			execute("DELETE FROM City WHERE country_name = ?", Arrays.asList(countryName));
			execute("DELETE FROM Country WHERE name = ? AND location = ?", Arrays.asList(countryName, locationName));
		}
	}  
    
	/**
     * Adds a country-species pair to the dataset. Upon attempting to add a duplicate, the dataset is not modified.
     * 
     * @param countryName the name of the country
     * @param speciesName the name of the species
     * @throws IllegalArgumentException if the country or species is not in the database
     */
    public static void addCountrySpecies(String countryName, String speciesName){
		if (!checkExist("Country", "name", countryName)) {
			throw new IllegalArgumentException("Country does not exist");
		}

		if (!checkExist("Species", "name", speciesName)) {
			throw new IllegalArgumentException("Species does not exist");
		}

		if (!checkPairExist("LivesIn", "country_name", "species_name", countryName, speciesName)) {
			execute("INSERT INTO LivesIn (country_name, species_name) VALUES (?, ?)", Arrays.asList(countryName, speciesName));
		}
	}
    
	/**
     * Removes a country-species pair from the dataset. If the pair does not exist, the dataset is not modified.
     * 
     * @param countryName the name of the country
     * @param speciesName the name of the species
     */
    public static void deleteCountrySpecies(String countryName, String speciesName){
		if (checkPairExist("LivesIn", "country_name", "species_name", countryName, speciesName)) {
			execute("DELETE FROM LivesIn WHERE country_name = ? AND species_name = ?", Arrays.asList(countryName, speciesName));
		}
	}
    
	/**
     * Adds a country-historicalEvent pair to the dataset. Upon attempting to add a duplicate, the dataset is not modified.
     * 
     * @param countryName the name of the country
     * @param eventName the name of the historicalEvent
     * @throws IllegalArgumentException if the country or historicalEvent is not in the database
     */
    public static void addCountryEvent(String countryName, String eventName){
		if (!checkExist("Country", "name", countryName)) {
			throw new IllegalArgumentException("Country does not exist");
		}

		if (!checkExist("Event", "name", eventName)) {
			throw new IllegalArgumentException("Event does not exist");
		}

		if (!checkPairExist("InvolvesCountry", "country_name", "event_name", countryName, eventName)) {
			execute("INSERT INTO InvolvesCountry (country_name, event_name) VALUES (?, ?)", Arrays.asList(countryName, eventName));
		}
	}
    
	/**
     * Removes a country-historicalEvent pair from the dataset. If the pair does not exist, the dataset is not modified.
     * 
     * @param countryName the name of the country
     * @param eventName the name of the historicalEvent
     */
    public static void deleteCountryEvent(String countryName, String eventName){
		if (!checkPairExist("InvolvesCountry", "country_name", "event_name", countryName, eventName)) {
			execute("DELETE FROM InvolvesCountry WHERE country_name = ? AND event_name = ?", Arrays.asList(countryName, eventName));
		}
	}
    
	/**
     * Returns a list of geographic markers (both natural and man-made) that this country contains. Each element in the list will be an country-location pair, 
     * and each list element will have keys "countryName" and "markerName", which will give the attributes of each pair.
     * 
     * @param countryName The name of the country we are considering
     * @return A list of country-mearker pairs of a single country, or an empty list if there is none.
     */
    public static List<Map<String, String>> getCountryMarkers(String countryName, List<String> attributes){
		List<Map<String, String>> locations = getData("Country", Arrays.asList("location"), "name", countryName);
		if (!locations.isEmpty()) {
			return getData("GeographicMarker", attributes, "location_name", locations.get(0).get("location"));
		}
		return null;
	}
    
	/**
     * Returns a list of cities that this country contains. Each element in the list will be an country-city pair, 
     * and each list element will have keys "countryName" and "cityName", which will give the attributes of each pair.
     * 
     * @param countryName The name of the country we are considering
     * @return A list of country-city pairs of a single country, or an empty list if there is none.
     */
    public static List<Map<String, String>> getCountryCities(String countryName, List<String> attributes){
		return getData("City", attributes, "country_name", countryName);
	}
    
	/**
     * Adds a country-species pair to the dataset. Upon attempting to add a duplicate, the dataset is not modified.
     * 
     * @param countryName the name of the country
     * @param resourceName the name of the resource
     * @throws IllegalArgumentException if the country or resource is not in the database
     */
    public static void addResourceCountry(String countryName, String resourceName){
		if (!checkExist("Country", "name", countryName)) {
			throw new IllegalArgumentException("Country does not exist");
		}

		if (!checkExist("Resources", "name", resourceName)) {
			throw new IllegalArgumentException("Resource does not exist");
		}

		if (!checkPairExist("HasResource", "country_name", "resource_name", countryName, resourceName)) {
			execute("INSERT INTO HasResource (country_name, resource_name) VALUES (?, ?)", Arrays.asList(countryName, resourceName));
		}
	}

	/**
     * Returns a list of species that live in this country. Each element in the list will be an country-city pair, 
     * and each list element will have keys "countryName" and "cityName", which will give the attributes of each pair.
     * 
     * @param countryName The name of the country we are considering
     * @return A list of country-species pairs of a single country, or an empty list if there is none.
     */
    public static List<Map<String, String>> getCountrySpecies(String countryName, List<String> attributes){
		return getData("LivesIn", attributes, "country_name", countryName);
	}
    
	/**
     * Returns a list of historical events that this country was involved in. Each element in the list will be an country-historicalEvent pair, 
     * and each list element will have keys "countryName" and "eventName", which will give the attributes of each pair.
     * 
     * @param countryName The name of the country we are considering
     * @return A list of country-historicalEvent pairs of a single historicalEven, or an empty list if there is none.
     */
    public static List<Map<String, String>> getCountryEvents(String countryName, List<String> attributes){
		return getData("InvolvesCountry", attributes, "country_name", countryName);
	}
    
	/**
     * Adds a city to the dataset.
     * 
     * @param name the name of the city, must be 50 characters or less. Will be cut short otherwise.
     * @param location the location the city is in. Must be a location in the dataset.
     * @param country the country the city is in. Must be the country that contains the selected location.
     * @throws IllegalArgumentException if a city with that name already exists, or the country-location pair is invalid
     */
    public static void addCity(String name, String location, String country){
		if (name == null || location == null || country == null) {
			throw new IllegalArgumentException("City name, location, or country cannot be null");
		}

		name = check(name, 50);

		if (checkExist("City", "name", name)) {
			throw new IllegalArgumentException("City already exist");
		}

		if (!checkExist("Country", "name", country)) {
			throw new IllegalArgumentException("Country does not exist");
		} else {
			execute("INSERT INTO City (name, country_name, location) VALUES (?, ?, ?)", Arrays.asList(name, country, location));
		}
	}
 
	/**
     * Deletes a city from the dataset. If trying to delete something that doesn't exist, the dataset is not modified.
     * 
     * @param name the name of the city
     * 
     */
    public static void deleteCity(String name) {
		if (checkExist("City", "name", name)) {
			execute("DELETE FROM City WHERE name = ?", Arrays.asList(name));
		}
    }

	/**
     * Returns a list of cities. Each element in the list will be a single city, 
     * and each list element will have keys "name", "location", and "country", which will give the attributes of that City.
     * 
     * @return A list of cities in the dataset, or an empty list if there are none
     */
    public static List<Map<String, String>> getCities(List<String> attributes){
		return getData("City", attributes);
	}
    
	/**
     * Adds a man-made marker to the dataset.
     * 
     * @param name the name of the marker, must be 50 characters or less. Will be cut short otherwise.
     * @param location the location of this marker. Must be a location that exists.
     * @param country the country of this marker. Must the country of the selected location.
     * @param buildDate the marker was built.
     * @throws IllegalArgumentException if a man-made marker with that name already exists, or if the country-location pair is invalid.
     */
    public static void addManMadeMarker(String name, String location, String country, LocalDate buildDate){
		if (name == null || location == null || country == null || buildDate == null) {
			throw new IllegalArgumentException("Marker name, location, date, or country cannot be null");
		}

		name = check(name, 50);

		if (checkExist("ManMadeMarker", "marker_name", name)) {
			throw new IllegalArgumentException("Marker already exist");
		}

		if (!checkPairExist("Country", "name", "location", country, location)) {
			throw new IllegalArgumentException("Country location pair is invalid");
		}

		if (!checkExist("GeographicMarker", "name", name)) {
			execute("INSERT INTO GeographicMarker (name, location_name) VALUES (?, ?)", Arrays.asList(name, location));
		}

		try {
			PreparedStatement ps = db.prepareStatement("INSERT INTO ManMadeMarker (marker_name, builtDate) VALUES (?, ?)");
			ps.setString(1, name);
			ps.setDate(2, java.sql.Date.valueOf(buildDate));
			ps.executeUpdate();
			db.commit();
			ps.close();
		} catch (SQLException e) {
			System.out.println(EXCEPTION_TAG + " " + e.getMessage());
			rollbackConnection();
		}
	}

	/**
     * Deletes a man-made marker from the dataset. If trying to delete something that doesn't exist, the dataset is not modified.
     * 
     * @param name the name of the man-made marker
     * 
     */
    public static void deleteManMadeMarker(String name) {
		if (checkExist("ManMadeMarker", "name", name)) {
			execute("DELETE FROM ManMadeMarker WHERE name = ?", Arrays.asList(name));
		}
    }
        
	/**
     * Returns a list of man-made geographic markers. Each element in the list will be a single marker, 
     * and each list element will have keys "name", "location", "country", and "dateBuilt", which will give the attributes of that marker.
     * 
     * @return A list of man-made markers in the dataset, or an empty list if there are none
     */
    public static List<Map<String, String>> getManMadeMarker(List<String> attributes){
		return getData("ManMadeMarker", attributes);
	}

	public static List<Map<String, String>> getGeographicMarker(List<String> attributes){
		return getData("GeographicMarker", attributes);
	}
    
	/**
     * Adds a natural marker to the dataset.
     * 
     * @param name the name of the marker, must be 50 characters or less. Will be cut short otherwise.
     * @param location the location of this marker. Must be a location that exists.
     * @param country the country of this marker. Must the country of the selected location.
     * @param discoveredDate the date of discover of this marker
     * @throws IllegalArgumentException if a natural marker with that name already exists, or if the country-location pair is invalid.
     */
    public static void addNaturalMarker(String name, String location, String country, LocalDate discoveredDate){
		if (name == null || location == null || country == null || discoveredDate == null) {
			throw new IllegalArgumentException("Marker name, location, date, or country cannot be null");
		}

		name = check(name, 50);

		if (!checkPairExist("Country", "name", "location", country, location)) {
			throw new IllegalArgumentException("Country location pair is invalid");
		}

		if (!checkExist("GeographicMarker", "name", name)) {
			execute("INSERT INTO GeographicMarker (name, location_name) VALUES (?, ?)", Arrays.asList(name, location));
		}

		if (checkExist("NaturalMarker", "marker_name", name)) {
			throw new IllegalArgumentException("Marker already exist");
		} else {
			try {
				PreparedStatement ps = db.prepareStatement("INSERT INTO NaturalMarker (marker_name, discoverDate) VALUES (?, ?)");
				ps.setString(1, name);
				ps.setDate(2, java.sql.Date.valueOf(discoveredDate));
				ps.executeUpdate();
				db.commit();
				ps.close();
			} catch (SQLException e) {
				System.out.println(EXCEPTION_TAG + " " + e.getMessage());
				rollbackConnection();
			}
		}
	}

	/**
     * Deletes a natural marker from the dataset. If trying to delete something that doesn't exist, the dataset is not modified.
     * 
     * @param name the name of the natural marker
     * 
     */
    public static void deleteNaturalMarker(String name) {
		if (checkExist("NaturalMarker", "marker_name", name)) {
			execute("DELETE FROM NaturalMarker WHERE marker_name = ?", Arrays.asList(name));
		}
    }

	/**
     * Returns a list of natural geographic markers. Each element in the list will be a single marker, 
     * and each list element will have keys "name", "location", "country", and "dateBuilt", which will give the attributes of that marker.
     * @return A list of natural markers in the dataset, or an empty list if there are none
     */
    public static List<Map<String, String>> getNaturalMarker(List<String> attributes){
		return getData("NaturalMarker", attributes);
	}
    
	/**
     * Returns a list of rows caused by joining Abilities with Person on the inventor name, such that it obeys the where clause.
     * and each list element will have a subset of keys ["abilityName", "abilityDescription", "personName", "personSpecies"]. 
     * 
     * @param where a list of where clauses. Each element has 3 keys: 'CONTROL', which is either 0 or 1, 'COL', which is one of 
     *      ["abilityName", "abilityDescription", "personName", "personSpecies"], and "VALUE" which is a string that represents
     *      the value of that row we want to match.
     * @return A list of people-numInventions paris, or an empty list if no inventions in the dataset.
     */
    public static List<Map<String, String>> getAbilityInventorJoin(List<Map<String, String>> where){
		String query = "SELECT Person.name as personName, Person.species_name as personSpecies, Ability.name as abilityName, Ability.description as abilityDescription FROM Person INNER JOIN Invented ON (Invented.person_name = Person.name) INNER JOIN Ability ON (Invented.ability_name = Ability.name)";
        
		Map<String, String> aliasToReal = new HashMap<>();
        aliasToReal.put("PERSONNAME", "Person.name ");
        aliasToReal.put("PERSONSPECIES", "Person.species_name ");
        aliasToReal.put("ABILITYNAME", "Ability.name ");
        aliasToReal.put("ABILITYDESCRIPTION", "Ability.description");

		if(!where.isEmpty()) {
            query = query + " WHERE " + aliasToReal.get(where.get(0).get("COL")) + "= '" + where.get(0).get("VALUE").replaceAll("'", "\'") + "'";

            for (int i = 1; i < where.size(); i++) {
                query = query + " " + where.get(i).get("CONTROL").replaceAll("'", "\'") + " " + aliasToReal.get(where.get(i).get("COL")) + "= '" + where.get(i).get("VALUE").replaceAll("'", "\'") + "'";
            }
        }

		System.out.println(query);
		
        // if(!where.isEmpty()) {
		// 	query = query + aliasToReal.get(where.get(0).get("COL")) + "= \'" + where.get(0).get("VALUE") + "\'";

        //     for (int i = 1; i < where.size(); i++) {
		// 		query = query + " " + where.get(i).get("CONTROL") + " " + aliasToReal.get(where.get(i).get("COL")) + "= '" + where.get(i).get("VALUE") + "'";
        //     }
        // }

		List<Map<String, String>> result = new ArrayList<>();
        try {
            PreparedStatement ps = db.prepareStatement(query);

            ResultSet rs = ps.executeQuery();
            ResultSetMetaData md = rs.getMetaData();
            int count = md.getColumnCount();

            while (rs.next()) {
                Map<String, String> row = new HashMap<>();
                for (int i = 1; i <= count; i++) {
                    row.put(md.getColumnName(i), rs.getString(i));
                }
                result.add(row);
            } 
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " " + e.getMessage());
            rollbackConnection();
        }
		
		return result;
	}
    
    /**
     * Returns a list of people matched with their number of abilities invented. Each element in the list will be a single marker, 
     * and each list element will have a subset of keys ["person", "numInventions"], 
     * which will give the attributes of each entity. Only People who've invented at least CUTOFF abilities will be included
     * 
     * @return A list of people-numInventions paris, or an empty list if no inventions in the dataset.
     */
	public static List<Map<String, String>> getPersonNumInventions(int cutoff){
        List<Map<String, String>> result = new ArrayList<>();
        String query = "SELECT person_name AS person, COUNT(*) AS numInventions FROM Invented GROUP BY person_name HAVING COUNT(*) >= ?";
        try {
            PreparedStatement ps = db.prepareStatement(query);
            ps.setInt(1, cutoff);

            ResultSet rs = ps.executeQuery();
            ResultSetMetaData md = rs.getMetaData();
            int count = md.getColumnCount();

            while (rs.next()) {
                Map<String, String> row = new HashMap<>();
                for (int i = 1; i <= count; i++) {
                    row.put(md.getColumnName(i), rs.getString(i));
                }
                result.add(row);
            } 
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " " + e.getMessage());
            rollbackConnection();
        }

        return result;
    }

	/**
     * Returns a list of species matched with their number of abilities invented. Each element in the list will be a single marker, 
     * and each list element will have a subset of keys ["species", "numInventions"], 
     * which will give the attributes of each entity.
     * 
     * @return A list of people-numInventions paris, or an empty list if no inventions in the dataset.
     */
	public static List<Map<String, String>> getSpeciesNumInventions(){
        List<Map<String, String>> result = new ArrayList<>();
        String query = "SELECT species, AVG(InventionsPerPerson) AS AverageInventionsSpecies FROM (SELECT Species.name AS species, Person.name, COUNT(Person.name) AS InventionsPerPerson FROM Species INNER JOIN Person ON Species.name = Person.species_name INNER JOIN Invented ON Person.name = Invented.person_name GROUP BY Species.name, Person.name) PersonInventions GROUP BY species";
		
		try {
            PreparedStatement ps = db.prepareStatement(query);

            ResultSet rs = ps.executeQuery();
            ResultSetMetaData md = rs.getMetaData();
            int count = md.getColumnCount();

            while (rs.next()) {
                Map<String, String> row = new HashMap<>();
                for (int i = 1; i <= count; i++) {
                    row.put(md.getColumnName(i), rs.getString(i));
                }
                result.add(row);
            } 
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " " + e.getMessage());
            rollbackConnection();
        }

        return result;
    }

    /**
     * Returns a list of people involved in inventing every single ability in the dataset. Each element in the list will be a single marker, 
     * and each list element will have a subset of keys ["person", "numInventions"], 
     *
     * @return A list of people-numInventions paris, where a person is included only if they were part of inventing
     *      every single ability, or an empty list if no prolific inventors in the dataset.
     */
    public static List<Map<String, String>> getProlificInventor(){
        List<Map<String, String>> result = new ArrayList<>();
        String query = "SELECT person_name, COUNT(DISTINCT ability_name) AS numInventions FROM Invented GROUP BY person_name HAVING COUNT(DISTINCT ability_name) = (SELECT COUNT(*) FROM Ability)";

		try {
            PreparedStatement ps = db.prepareStatement(query);

            ResultSet rs = ps.executeQuery();
            ResultSetMetaData md = rs.getMetaData();
            int count = md.getColumnCount();

            while (rs.next()) {
                Map<String, String> row = new HashMap<>();
                for (int i = 1; i <= count; i++) {
                    row.put(md.getColumnName(i), rs.getString(i));
                }
                result.add(row);
            } 
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " " + e.getMessage());
            rollbackConnection();
        }

        return result;
	}

	// private List<Map<String, String>> testWheres() {
    //     List<Map<String, String>> wheres = new ArrayList<>();
    //     Map<String, String> exampleOne = new HashMap<>();
    //     exampleOne.put("COL", "abilityName");
    //     exampleOne.put("VALUE", "Flight");
    //     exampleOne.put("CONTROL", "AND");
    //     wheres.add(exampleOne);
    //     Map<String, String> exampleTwo = new HashMap<>();
    //     exampleTwo.put("COL", "personSpecies");
    //     exampleTwo.put("VALUE", "Adam");
    //     exampleTwo.put("CONTROL", "OR");
    //     wheres.add(exampleTwo);
    //     return wheres;
    // }
    
	/**
     * Update a table of an entity
     * 
     * 
     * @param table the table we are updating.
     * @param name The primary key of the row
     * @param col the col we are updating
     * @value the new value.
     */ 
    public static void update(String table, String name, String col, String value) {
        
    }
    
    /**
     * Update a table of a relationship.
     * 
     * 
     * @param table the table we are updating.
     * @param attributeOne the first attribute we have
     * @param oldValueOne the old value of attributeOne
     * @param attributeTwo the second attribute we have
     * @param oldValueTwo the oldValue of the second attribute.
     * @param changeCol the column whose value we wish to alter.
     * @param newVal the new value we want to set changeCol to
     */ 
    public static void updatePair(String table, String attributeOne, String oldValueOne, String attributeTwo, String oldValueTwo, String changeCol, String newVal) {
        
    }
    
	public void createTable(String table, String attributes) {
		dropTableIfExists(table);
		try {
			Statement s = db.createStatement();
			s.executeUpdate("CREATE TABLE " + table + " " + attributes);
		} catch (SQLException e) {
			System.out.println(EXCEPTION_TAG + " " + e.getMessage() + table);
		}
	}

	public void dropTableIfExists(String table) {
		try {
        	Statement s = db.createStatement();
    		s.executeUpdate("DROP TABLE " + table + " CASCADE CONSTRAINTS");
		} catch (SQLException e) {
		}
    }

	public void setup() {
		// Entity
		createTable("Ability", "(name VARCHAR(30) PRIMARY KEY, description VARCHAR(150))");
		createTable("Species", "(name VARCHAR(30) PRIMARY KEY)");
		createTable("Resources", "(name VARCHAR(30) PRIMARY KEY, description VARCHAR(150))");
		createTable("Person", "(name VARCHAR(30) PRIMARY KEY, occupation VARCHAR(30), dob DATE, species_name VARCHAR(30), FOREIGN KEY (species_name) REFERENCES Species(name) ON DELETE CASCADE)");
		createTable("Event", "(name VARCHAR(30) PRIMARY KEY, description VARCHAR(150))");
		createTable("Country", "(name VARCHAR(30) PRIMARY KEY, capital VARCHAR(30), location VARCHAR(30) UNIQUE)");
		createTable("City", "(name VARCHAR(30), country_name VARCHAR(30), location VARCHAR(30), PRIMARY KEY (name, country_name), FOREIGN KEY (country_name) REFERENCES Country(name))");
		createTable("GeographicMarker", "(name VARCHAR(30) PRIMARY KEY, location_name VARCHAR(30), FOREIGN KEY (location_name) REFERENCES Country(location) ON DELETE CASCADE)");
		createTable("NaturalMarker", "(marker_name VARCHAR(30), discoverDate DATE, PRIMARY KEY (marker_name), FOREIGN KEY (marker_name) REFERENCES GeographicMarker(name) ON DELETE CASCADE)");
		createTable("ManMadeMarker", "(marker_name VARCHAR(30), builtDate DATE, PRIMARY KEY (marker_name), FOREIGN KEY (marker_name) REFERENCES GeographicMarker(name) ON DELETE CASCADE)");
		
		// Ability relationships
		createTable("Invented", "(ability_name VARCHAR(30), person_name VARCHAR(30), PRIMARY KEY (ability_name, person_name), FOREIGN KEY (ability_name) REFERENCES Ability(name) ON DELETE CASCADE, FOREIGN KEY (person_name) REFERENCES Person(name) ON DELETE CASCADE)");
		createTable("Requires", "(ability_name VARCHAR(30), resource_name VARCHAR(30), PRIMARY KEY (ability_name, resource_name), FOREIGN KEY (ability_name) REFERENCES Ability(name) ON DELETE CASCADE, FOREIGN KEY (resource_name) REFERENCES Resources(name) ON DELETE CASCADE)");
		createTable("Mastered","(ability_name VARCHAR(30), species_name VARCHAR(30), PRIMARY KEY (ability_name, species_name), FOREIGN KEY (ability_name) REFERENCES Ability(name) ON DELETE CASCADE, FOREIGN KEY (species_name) REFERENCES Species(name) ON DELETE CASCADE)");
		
		// Person relationships
		createTable("InvolvesEvent", "(person_name VARCHAR(30), event_name VARCHAR(30), PRIMARY KEY (person_name, event_name), FOREIGN KEY (event_name) REFERENCES Event(name) ON DELETE CASCADE, FOREIGN KEY (person_name) REFERENCES Person(name) ON DELETE CASCADE)");
		
		// Species relationships
		createTable("Loves", "(resource_name VARCHAR(30), species_name VARCHAR(30), PRIMARY KEY (resource_name, species_name), FOREIGN KEY (resource_name) REFERENCES Resources(name) ON DELETE CASCADE, FOREIGN KEY (species_name) REFERENCES Species(name) ON DELETE CASCADE)");
		
		// Country
		createTable("LivesIn", "(species_name VARCHAR(30), country_name VARCHAR(30), PRIMARY KEY (species_name, country_name), FOREIGN KEY (species_name) REFERENCES Species(name) ON DELETE CASCADE, FOREIGN KEY (country_name) REFERENCES Country(name) ON DELETE CASCADE)");
		createTable("InvolvesCountry", "(country_name VARCHAR(30), event_name VARCHAR(30), PRIMARY KEY (country_name, event_name), FOREIGN KEY (event_name) REFERENCES Event(name) ON DELETE CASCADE, FOREIGN KEY (country_name) REFERENCES Country(name) ON DELETE CASCADE)");
		createTable("HasResource", "(resource_name VARCHAR(30), country_name VARCHAR(30), PRIMARY KEY (country_name, resource_name), FOREIGN KEY (resource_name) REFERENCES Resources(name) ON DELETE CASCADE, FOREIGN KEY (country_name) REFERENCES Country(name) ON DELETE CASCADE)");
	}

	public void test() {
		setup();

		addAbility("Strength", "Measures physical power and how much you can carry");
		addAbility("Flight", "Measures flying power and how fast you can fly");
		addAbility("Wisdom", "Measures perception, insight, and willpower");
		addAbility("Charisma", "Measures force of personality, persuasion, and leadership");
		addAbility("Speed", "Measures how far your character can move during a turn");
		addAbility("Dexterity", "Measures agility, reflexes, and balance");

		addSpecies("Dwarf");
		addSpecies("Gnome");
		addSpecies("Dragonborn");
		addSpecies("Halfling");
		addSpecies("Tiefling");

		addPerson("Lyra", "Wizard", LocalDate.of(1010, 4,23), "Gnome");		
		addPerson("Adam", "Ranger", LocalDate.of(1010, 4,23), "Gnome");		
		addPerson("Elara", "Ranger", LocalDate.of(934, 10,30), "Halfling");
		addPerson("Kaelen", "Alchemist", LocalDate.of(2000, 11,23), "Dwarf");
		addPerson("Vespera", "Warlock", LocalDate.of(547, 3,11), "Halfling");
		addPerson("Thalion", "Paladin", LocalDate.of(1975, 7,23), "Tiefling");

		addResource("Gold", "The primary currency for buying gear and services");
		addResource("Mana", "Sometimes used in custom rules as an alternative to spell slots");
		addResource("Rations", "Food supplies needed during travel and long rests in the wilderness");			
		addResource("Potions", "Healing potions or magical elixirs used in or out of combat");
		addResource("Ammo", "Ammunition for ranged weapons like bows or crossbows");

		addAbilityResource("Strength", "Rations");
		addAbilityResource("Wisdom", "Mana");
		addAbilityResource("Speed", "Gold");
		addAbilityResource("Speed", "Ammo");
		addAbilityResource("Dexterity", "Potions");
		
		addAbilitySpecies("Strength", "Dwarf");
		addAbilitySpecies("Wisdom", "Dwarf");
		addAbilitySpecies("Speed", "Dwarf");
		addAbilitySpecies("Charisma", "Dwarf");
		addAbilitySpecies("Wisdom", "Dragonborn");
		addAbilitySpecies("Charisma", "Dragonborn");
		addAbilitySpecies("Wisdom", "Tiefling");
		addAbilitySpecies("Speed", "Halfling");
		addAbilitySpecies("Dexterity", "Gnome");
		addAbilitySpecies("Strength", "Gnome");

		addAbilityPerson("Strength", "Lyra");
		addAbilityPerson("Charisma", "Lyra");
		addAbilityPerson("Flight", "Lyra");
		addAbilityPerson("Wisdom", "Lyra");
		addAbilityPerson("Speed", "Lyra");
		addAbilityPerson("Dexterity", "Lyra");
		addAbilityPerson("Wisdom", "Kaelen");
		addAbilityPerson("Charisma", "Kaelen");
		addAbilityPerson("Speed", "Vespera");
		addAbilityPerson("Strength", "Adam");
		addAbilityPerson("Flight", "Adam");

		addEvent("Forage Uprising", "Dwarves rebelled against the dark king");
		addEvent("Battle of Twilight", "Elves defended the moon grove");
		addEvent("The Mage Purge", "A fearful king ordered the execution of all spellcasters after a magical uprising");
		addEvent("The Rise of the Dragonlords", "A time when dragon-riding knights ruled over much of the continent");
		addEvent("The Night of Burning Stars", "A celestial event rained fire across the world, believed to be a sign from the gods");

		addCountry("Kingdom of Eldoria", "Eldor City", "Eldor Forest");
		addCountry("Elven Realms", "Moonshade", "Moonlit Glade");
		addCountry("Dragonlands", "Drakspire", "Dragonspire Mountains");
		addCountry("Celestial Empire", "Starfall", "Starfall Plains");
		addCountry("Dwarf Holds", "Irondeep", "Irondeep Mines");

		addEventPeople("Forage Uprising", "Thalion");
		addEventPeople("Battle of Twilight", "Elara");
		addEventPeople("The Mage Purge", "Lyra");
		addEventPeople("The Rise of the Dragonlords", "Kaelen");
		addEventPeople("The Night of Burning Stars", "Vespera");

		addResourceSpecies("Gold", "Dwarf");
		addResourceSpecies("Mana", "Tiefling");
		addResourceSpecies("Rations", "Halfling");
		addResourceSpecies("Potions", "Gnome");
		addResourceSpecies("Ammo", "Dragonborn");

		addResourceCountry("Kingdom of Eldoria", "Gold");
		addResourceCountry("Elven Realms", "Mana");
		addResourceCountry("Dwarf Holds", "Rations");
		addResourceCountry("Dragonlands", "Ammo");
		addResourceCountry("Celestial Empire", "Potions");

		addCity("Eldor City", "Eldor Forest", "Kingdom of Eldoria");
		addCity("Moonshade", "Moonlit Glade", "Elven Realms");
		addCity("Drakspire", "Dragonspire Mountains", "Dragonlands");
		addCity("Starfall", "Starfall Plains", "Celestial Empire");
		addCity("Irondeep", "Irondeep Mines", "Dwarf Holds");

		addNaturalMarker("Whispering Falls", "Eldor Forest", "Kingdom of Eldoria", LocalDate.of(1526, 6, 27));
		addNaturalMarker("Moonlit Lake", "Moonlit Glade", "Elven Realms", LocalDate.of(1667, 8, 7));
		addNaturalMarker("Dragon’s Peak", "Dragonspire Mountains", "Dragonlands", LocalDate.of(1904, 3, 12));
		addNaturalMarker("Starfall Observatory", "Starfall Plains", "Celestial Empire", LocalDate.of(1525, 8, 19));
		addNaturalMarker("Irondeep Cavern", "Irondeep Mines", "Dwarf Holds", LocalDate.of(1005, 2, 20));

		addManMadeMarker("Whispering Falls", "Eldor Forest", "Kingdom of Eldoria", LocalDate.of(1004, 11, 7));
		addManMadeMarker("Moonlit Lake", "Moonlit Glade", "Elven Realms", LocalDate.of(567, 12, 25));
		addManMadeMarker("Dragon’s Peak", "Dragonspire Mountains", "Dragonlands", LocalDate.of(1900, 2, 14));
		addManMadeMarker("Starfall Observatory", "Starfall Plains", "Celestial Empire", LocalDate.of(985, 8, 19));
		addManMadeMarker("Irondeep Cavern", "Irondeep Mines", "Dwarf Holds", LocalDate.of(426, 2, 20));

		addCountrySpecies("Kingdom of Eldoria", "Dwarf");
		addCountrySpecies("Elven Realms", "Halfling");
		addCountrySpecies("Dwarf Holds", "Gnome");
		addCountrySpecies("Dragonlands", "Dragonborn");
		addCountrySpecies("Celestial Empire", "Tiefling");

		addCountryEvent("Kingdom of Eldoria", "Forage Uprising");
		addCountryEvent("Elven Realms", "Battle of Twilight");
		addCountryEvent("Kingdom of Eldoria", "The Mage Purge");
		addCountryEvent("Dragonlands", "The Rise of the Dragonlords");
		addCountryEvent("Celestial Empire", "The Night of Burning Stars");

		// List<Map<String, String>> s = getAbilityInventorJoin(testWheres());
		// for (Map<String, String> sp : s) {
		// 	System.out.println(sp);
		// }
	}
}