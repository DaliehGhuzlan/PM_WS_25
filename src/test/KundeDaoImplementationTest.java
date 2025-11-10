package test;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import business.kunde.DatabaseConnection;
import business.kunde.Kunde;
import business.kunde.KundeDaoImplementation;

class KundeDaoImplementationTest {
	
	// Datenbank Verbindung fürs Testen herstellen
	static Connection con = DatabaseConnection.getInstance().getConnection();

	static String url = "jdbc:mysql://sr-labor.ddns.net:3306/PM_Gruppe_C";
	static String user = "PM_Gruppe_C";
	static String pass = "123456789";

	// Daten in Kunden Löschen nach jeden Test
	@AfterEach void clearTable() throws SQLException{
		con.createStatement().execute("DELETE FROM Kunde"); 
	}

	// Verbindung zur Datenbank trennen
	@AfterAll
	static void tearDown() throws SQLException {
		con.close();
	}

	// Ueberpruefen ob tatsächlich der uebergebene Kunde hinzugefuegt wurde
	@Test
	void testAddKundeErfolgreich() throws SQLException {

		// TestVariablen
		int hausNummer = 1;
		String vorname = "Max";
		String nachname = "Mustermann";

		Kunde kunde = new Kunde();
		kunde.setHausnummer(hausNummer);
		kunde.setVorname(vorname);
		kunde.setNachname(nachname);

		KundeDaoImplementation kundeDAO = new KundeDaoImplementation();
		kundeDAO.addKunde(kunde);

		// Kunden mit der Hausnummer aus der Datenbank Kunden Tabelle aufgreifen
		PreparedStatement ps = con.prepareStatement("SELECT * FROM Kunde WHERE Haus_Hausnr = ?");
		ps.setInt(1, hausNummer);
		ResultSet rs = ps.executeQuery();

		// Gefundene Kunde mit der uebergebende Hausnummer existiert in der Datenbank
		assertTrue(rs.next(), "Kunde sollte in der DB existieren.");
		assertEquals(vorname, rs.getString("Vorname"));
		assertEquals(nachname, rs.getString("Nachname"));
		rs.close();
		ps.close();

	}
	
	// Testen ob die KundenDaten, AKTUELL nur Vorname, Nachname
	// Leer sind und es dann dementprechend einen SQLException auch "wirft"
	@Test
	void testAddKundeLeereDaten() throws SQLException {
		// TestVariablen
		int hausNummer = 4;
		String vorname = "";
		String nachname = "";

		Kunde kunde = new Kunde();
		kunde.setHausnummer(hausNummer);
		kunde.setVorname(vorname);
		kunde.setNachname(nachname);

		KundeDaoImplementation kundeDAO = new KundeDaoImplementation();
		
		assertThrows(SQLException.class, () -> kundeDAO.addKunde(kunde));
	}

}
