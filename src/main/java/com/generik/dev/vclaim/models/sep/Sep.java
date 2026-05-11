package com.generik.dev.vclaim.models.sep;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

//import com.fasterxml.jackson.annotation.JsonIgnore;
//import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Sep {
	private String assestmenPel;
	private String catatan;
	private String diagnosa;
	private String flagProcedure;
//	@JsonIgnore
	private Informasi informasi;
	private String jnsPelayanan;
	private String kdPenunjang;
	private String kdPoli;
	private String kelasRawat;
	private String noRujukan;
	private String noSep;
	private String penjamin;
	private Peserta peserta;	
	private String poli;
	private String poliEksekutif;
	private String tglSep;
	private String tujuanKunj;
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class Peserta {
		private String asuransi;
		private String noKartu;
		private String nama;
		private String tglLahir;
		private String noMr;
		private String kelamin;
		private String jnsPeserta;
		private String hakKelas;
		private String statusPRB;
		private String potensiPRB;
		private String kdStatusPRB;
	}
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	@JsonIgnoreProperties({"eSEP"})
	public class Informasi {	
		private String dinsos;
		private String eSEP;
		private String noSKTM;
		private String prolanisPRB;
	}
}

