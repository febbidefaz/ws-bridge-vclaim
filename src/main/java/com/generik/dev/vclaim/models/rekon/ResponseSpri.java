package com.generik.dev.vclaim.models.rekon;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResponseSpri {
	private String noSPRI;
	private String tglRencanaKontrol;
	private String namaDokter;
	private String noKartu;
	private String nama;
	private String kelamin;
	private String tglLahir;
	private String namaDiagnosa;
}
