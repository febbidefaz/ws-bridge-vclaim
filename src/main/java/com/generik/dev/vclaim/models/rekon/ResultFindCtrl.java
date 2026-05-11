package com.generik.dev.vclaim.models.rekon;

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
public class ResultFindCtrl {	
	private String noSuratKontrol;
	private String tglRencanaKontrol;
	private String tglTerbit;
	private String jnsKontrol;
	private String poliTujuan;
	private String namaPoliTujuan;
	private String kodeDokter;
	private String namaDokter;
	private String flagKontrol;
	private String kodeDokterPembuat;
	private String namaDokterPembuat;
	private String namaJnsKontrol;
	private Sep sep;
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor	
	public class Sep {
		private String noSep;
		private String tglSep;
		private String jnsPelayanan;
		private String poli;
		private String diagnosa;
		private Peserta peserta;
		private ProvUmum provUmum;
		private ProvPerujuk provPerujuk;
		
		@Getter
		@Setter
		@NoArgsConstructor
		@AllArgsConstructor	
		public class Peserta {
            private String noKartu;
            private String nama;
            private String tglLahir;
            private String kelamin;
            private String hakKelas;		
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
		public class ProvPerujuk {
            private String kdProviderPerujuk;
            private String nmProviderPerujuk;
            private String asalRujukan;
            private String noRujukan;
            private String tglRujukan;
		}		
	}
	

}
