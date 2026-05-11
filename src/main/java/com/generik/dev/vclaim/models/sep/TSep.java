package com.generik.dev.vclaim.models.sep;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TSep {
	private String noKartu;
	private String tglSep;
	private String ppkPelayanan;
	private String jnsPelayanan;
	private KlsRawat klsRawat;
	private String noMR;
	private Rujukan rujukan;
	private String catatan;
	private String diagAwal;
	private Poli poli;
	private CobPx cob;
	private KatarakPx katarak;
	private Jaminan jaminan;
	private String tujuanKunj;
	private String flagProcedure;
	private String kdPenunjang;
	private String assesmentPel;
	private Skdp skdp;
	private String dpjpLayan;
	private String noTelp;
	private String user;	
}
