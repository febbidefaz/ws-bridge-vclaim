package com.generik.dev.vclaim.models.sep;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PayLoadTglPlg {
	private String tglPulang;
	private String noSep;
	private String user;
	private String statusPulang;
	private String noSuratMeninggal;
	private String tglMeninggal;
	private String noLPManual;
}
