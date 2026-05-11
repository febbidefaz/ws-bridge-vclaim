package com.generik.dev.vclaim.entities;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value = "RESPONSESEP") 
@Getter
@Setter
@NoArgsConstructor
public class RespSep {
	@Id
	private Long id;
	private Long sepId;
	private String noSep;
	private LocalDate tglSep;
	private String jnsPelayanan;
	private String kelasRawat;
	private String diagnosa;
	private String noRujukan;
	private String poli;
	private String poliEksekutif;
	private String catatan;
	private String penjamin;
	private String noKartu;
	private String nama;
	private LocalDate tglLahir;
	private String noMr;
	private String kelamin;
	private String jnsPeserta;
	private String hakKelas;
	private String asuransi;
	private String dinsos;
	@Column(value = "prolanis_prb")
	private String prolanisPRB;
	@Column(value = "no_sktm")
	private String noSKTM;
	@Column(value = "status_prb")
	private String statusPRB;
	@Column(value = "potensi_prb")
	private String potensiPRB;
	@Column(value = "kdstatus_prb")
	private String kdStatusPRB;
	
	public RespSep(
			Long sepId, String noSep, LocalDate tglSep, String jnsPelayanan, 
			String kelasRawat, String diagnosa, String noRujukan, String poli, 
			String poliEksekutif, String catatan, String penjamin, String noKartu, 
			String nama, LocalDate tglLahir, String noMr, String kelamin, 
			String jnsPeserta, String hakKelas, String asuransi, String dinsos, 
			String prolanisPRB, String noSKTM, String statusPRB, String potensiPRB, 
			String kdStatusPRB) {
		
		super();
		this.sepId = sepId;
		this.noSep = noSep;
		this.tglSep = tglSep;
		this.jnsPelayanan = jnsPelayanan;
		this.kelasRawat = kelasRawat;
		this.diagnosa = diagnosa;
		this.noRujukan = noRujukan;
		this.poli = poli;
		this.poliEksekutif = poliEksekutif;
		this.catatan = catatan;
		this.penjamin = penjamin;
		this.noKartu = noKartu;
		this.nama = nama;
		this.tglLahir = tglLahir;
		this.noMr = noMr;
		this.kelamin = kelamin;
		this.jnsPeserta = jnsPeserta;
		this.hakKelas = hakKelas;
		this.asuransi = asuransi;
		this.dinsos = dinsos;
		this.prolanisPRB = prolanisPRB;
		this.noSKTM = noSKTM;
		this.statusPRB = statusPRB;
		this.potensiPRB = potensiPRB;
		this.kdStatusPRB = kdStatusPRB;
	}
	
}
