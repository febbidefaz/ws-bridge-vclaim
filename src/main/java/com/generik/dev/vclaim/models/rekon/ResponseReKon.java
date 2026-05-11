package com.generik.dev.vclaim.models.rekon;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ResponseReKon {
	private String noSuratKontrol;
	private String tglRencanaKontrol;
	private String namaDokter;
	private String noKartu;
	private String nama;
	private String kelamin;
	private String tglLahir;
	private String namaDiagnosa;
}
