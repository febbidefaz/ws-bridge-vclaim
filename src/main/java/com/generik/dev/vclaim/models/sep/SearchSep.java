package com.generik.dev.vclaim.models.sep;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties("eSEP")
public class SearchSep {
	private String noSep;
	private String tglSep;
	private String jnsPelayanan;
	private String kelasRawat;
	private String diagnosa;
	private String noRujukan;
	private String poli;
	private String poliEksekutif;
	private String catatan;
	private String penjamin;
	private Peserta peserta;
	private KlsRawat klsRawat;
	private String informasi;
	private String kdStatusKecelakaan;
	private String nmstatusKecelakaan;
	private Dpjp dpjp;
	private Kontrol kontrol;
	private LokasiKejadian lokasiKejadian;
	private String cob;
	private String katarak;
	private TujuanKunj tujuanKunj;
	private FlagProcedure flagProcedure;
	private KdPenunjang kdPenunjang;	
	private AssestmenPel assestmenPel;
	private String eSEP;
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class Dpjp {
	    private String kdDPJP;
	    private String nmDPJP;

	}
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class TujuanKunj {
	    private String kode;
	    private String nama;

	}	

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class FlagProcedure {
	    private String kode;
	    private String nama;
	}	

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class KdPenunjang {
	    private String kode;
	    private String nama;
	}	

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class AssestmenPel {
	    private String kode;
	    private String nama;
	}	
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class Kontrol {
	        private String noSurat;
	        private String kdDokter;
	        private String nmDokter;
	}

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class LokasiKejadian {
	    private String tglKejadian;
	    private String kdProp;
	    private String kdKab;
	    private String kdKec;
	    private String ketKejadian;
	    private String lokasi;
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
		private String statusPRB;
		private String potensiPRB;
		private String kdStatusPRB;
	}	


	

}
