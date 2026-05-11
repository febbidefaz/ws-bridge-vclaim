package com.generik.dev.vclaim.entities;

import org.springframework.data.relational.core.mapping.Table;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import org.springframework.data.annotation.Id;

@Table(value = "RESPONSECTRL")
@Getter
@Setter
@NoArgsConstructor

public class RespPxCtrlWeb {
	@Id
	private Long id;
	private String noSuratKontrol;
	private LocalDate tglRencanaKontrol;
	private String namaDokter;
	private String noKartu;
	private String nama;
	private String kelamin;
	private LocalDate tglLahir;
	private String namaDiagnosa;
	private Long appoId;
	
	public RespPxCtrlWeb(
			String noSuratKontrol, 
			LocalDate tglRencanaKontrol, 
			String namaDokter, 
			String noKartu, 
			String nama,
			String kelamin, 
			LocalDate tglLahir, 
			String namaDiagnosa, 
			Long appoId) {

		super();
		this.noSuratKontrol = noSuratKontrol;
		this.tglRencanaKontrol = tglRencanaKontrol;
		this.namaDokter = namaDokter;
		this.noKartu = noKartu;
		this.nama = nama;
		this.kelamin = kelamin;
		this.tglLahir = tglLahir;
		this.namaDiagnosa = namaDiagnosa;
		this.appoId = appoId;
	}	
}
