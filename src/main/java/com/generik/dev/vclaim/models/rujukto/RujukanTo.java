package com.generik.dev.vclaim.models.rujukto;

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
public class RujukanTo {	

	private String noRujukan;
	private String tglRujukan;
	private String tglRencanaKunjungan;
	private String tglBerlakuKunjungan;
	private Diagnosa diagnosa;
	private PoliTujuan poliTujuan;	
	private FaskesRujukan AsalRujukan;
	private TujuanRujukan tujuanRujukan;
	private Peserta peserta;		
	

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class PoliTujuan {
		private String kode;
		private String nama;
	}	
	

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class FaskesRujukan {
		private String kode;
		private String nama;
	}
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class Diagnosa {
		private String kode;
		private String nama;
	}

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class TujuanRujukan {
		private String kode;
		private String nama;
	}

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class Peserta {
		private String noKartu;
		private String nama;
		private String tglLahir;
		private String noMr;
		private String kelamin;
		private String jnsPeserta;
		private String hakKelas;
		private String asuransi;
	}	
	
}
