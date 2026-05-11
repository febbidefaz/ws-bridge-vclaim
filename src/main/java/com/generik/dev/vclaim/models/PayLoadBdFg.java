package com.generik.dev.vclaim.models;



import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PayLoadBdFg {
	private String noKartu;
	private String tglSep;
	private String jnsPelayanan;
	private String jnsPengajuan;
	private String keterangan;	
	private String user;
}
