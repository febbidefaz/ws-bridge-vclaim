package com.generik.dev.vclaim.models.rujukto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class TRujukan {
	private String noSep;
	private String tglRujukan;
	private String tglRencanaKunjungan;
	private String ppkDirujuk;
	private String jnsPelayanan;
	private String catatan;
	private String diagRujukan;
	private String tipeRujukan;
	private String poliRujukan;
	private String user;
}
