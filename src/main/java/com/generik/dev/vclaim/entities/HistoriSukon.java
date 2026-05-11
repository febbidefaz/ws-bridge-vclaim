package com.generik.dev.vclaim.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value = "BPJSHISTORISUKON")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HistoriSukon {
	@Id
	@Column(value = "ID")
	private Long id;
	
	@Column(value = "NOSURATKONTROL")
	private String noSuratKontrol;
	
	@Column(value = "JNSPELAYANAN")
	private String jnsPelayanan;
	
	@Column(value = "JNSKONTROL")
	private String jnsKontrol;
	
	@Column(value = "NAMAJNSKONTROL")
	private String namaJnsKontrol;
	
	@Column(value = "TGLRENCANAKONTROL")
	private String tglRencanaKontrol;
	
	@Column(value = "TGLTERBITKONTROL")
	private String tglTerbitKontrol;
	
	@Column(value = "NOSEPASALKONTROL")
	private String noSepAsalKontrol;
	
	@Column(value = "POLIASAL")
	private String poliAsal;
	
	@Column(value = "NAMAPOLIASAL")
	private String namaPoliAsal;
	
	@Column(value = "POLITUJUAN")
	private String poliTujuan;
	
	@Column(value = "NAMAPOLITUJUAN")
	private String namaPoliTujuan;
	
	@Column(value = "TGLSEP")
	private String tglSEP;
	
	@Column(value = "KODEDOKTER")
	private String kodeDokter;
	
	@Column(value = "NAMADOKTER")
	private String namaDokter;
	
	@Column(value = "NOKARTU")
	private String noKartu;
	
	@Column(value = "NAMA")
	private String nama;
	
	@Column(value = "TERBITSEP")
	private String terbitSEP;	
	
}
