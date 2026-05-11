package com.generik.dev.vclaim.models.sep;



import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PayLoadUpdateSep {
	private String noSep;
	private KlsRawat klsRawat;
	private String noMR;
	private String catatan;
	private String diagAwal;
	private Poli poli;
	private CobPx cob;
	private KatarakPx katarak;
	private JamEdit jaminan;
	private String dpjpLayan;
	private String noTelp;
	private String user;
}
