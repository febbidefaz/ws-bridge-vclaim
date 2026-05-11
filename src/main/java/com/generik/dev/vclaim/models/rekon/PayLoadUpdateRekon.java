package com.generik.dev.vclaim.models.rekon;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PayLoadUpdateRekon {
	private String noSuratKontrol;
	private String noSEP;
	private String kodeDokter;
	private String poliKontrol;
	private String tglRencanaKontrol;
	private String user;
}
