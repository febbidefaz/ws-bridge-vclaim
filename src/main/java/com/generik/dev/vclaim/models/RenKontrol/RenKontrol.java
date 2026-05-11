package com.generik.dev.vclaim.models.RenKontrol;

//import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
//import com.fasterxml.jackson.annotation.JsonIncludeProperties;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RenKontrol {
	
	private String noKartu;
	private String nik;
	private String nama;
	private String pisa;
	private String sex;
	private Mr mr;
	private String tglLahir;
	private String tglCetakKartu;
	private String tglTAT;
	private String tglTMT;
	private StatusPeserta statusPeserta;
	private ProvUmum provUmum;
	private JenisPeserta jenisPeserta;
	private HakKelas hakKelas;
	private Umur umur;
//	@JsonIgnore
	private Informasi informasi;
	private CobPs cob;
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class Mr {
		private String noMR;
		private String noTelepon;
	}
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class StatusPeserta {
		private String kode;
		private String keterangan;
	}

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class ProvUmum {
		private String kdProvider;
		private String nmProvider;
	}
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class JenisPeserta {
		private String kode;
		private String keterangan;
	}

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class HakKelas {
		private String kode;
		private String keterangan;
	}

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class Umur {
		private String umurSekarang;
		private String UmurSaatPelayanan;
	}
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	@JsonIgnoreProperties({"eSEP"})
	public class Informasi {
		private String dinsos;
		private String prolanisPRB;
		private String noSKTM;
		private String eSEP;
	}
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public class CobPs {
		private String noAsuransi;
		private String nmAsuransi;
		private String tglTAT;
		private String tglTMT;

	}

}
