package eredua.domeinua;

import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class Erabiltzailea {
	@Id
	private String izena;
	private String pasahitza;
	private String mota;
	/*
	 * 4. ¿Cómo recordar cuándo utilizar mappedBy? Situación ¿mappedBy?
	 * @OneToMany unidireccional No
	 * @ManyToOne unidireccional No
	 * @OneToMany + @ManyToOne bidireccional Sí, en @OneToMany
	 * @OneToOne bidireccional Sí, en el lado inverso
	 * @ManyToMany bidireccional Sí, en el lado inverso
	 * 
	 * LoginGertaera owner da Erabiltzailea duelako, eta Erabiltzailea ez du LoginGertaerea
	 **/
	@OneToMany(targetEntity = LoginGertaera.class, mappedBy = "erabiltzailea", fetch = FetchType.EAGER, cascade = {CascadeType.REMOVE,CascadeType.PERSIST})          
	private Set<LoginGertaera> gertaerak;

	public Erabiltzailea() {
	}

	public String getMota() {
		return mota;
	}

	public void setMota(String mota) {
		this.mota = mota;
	}

	public String getIzena() {
		return izena;
	}

	public void setIzena(String izena) {
		this.izena = izena;
	}

	public String getPasahitza() {
		return pasahitza;
	}

	public void setPasahitza(String pasahitza) {
		this.pasahitza = pasahitza;
	}

	public Set<LoginGertaera> getGertaerak() {
		return gertaerak;
	}

	public void setGertaerak(Set<LoginGertaera> gertaerak) {
		this.gertaerak = gertaerak;
	}

	public String toString() { // Erabiltzailea
		return izena + "/" + pasahitza + "/" + mota;
	}
}