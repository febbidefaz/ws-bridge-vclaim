package com.generik.dev.vclaim.models.RencanaKontrol;



import java.time.LocalDate;

//import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
//public class RenKontrolModel<T> {	
//	private T response;
//}
public class RenKontrolModel {	
//	private  response;
//	private String asalFaskes;
//	private List<ResponseRenKontrol> reponse;
	private String noSuratKontrol;
	private LocalDate tglTerbit;
	private LocalDate tglRencanaKontrol;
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
	public class Sep {
		

			private String noSep;
			private LocalDate tglSep;
			private String jnsPelayanan;
			private String poli;
			private String diagnosa;
			
			private Peserta peserta;
			@Getter
			@Setter
			@NoArgsConstructor
			public class Peserta {
	            private String noKartu;
	            private String nama;
	            private LocalDate tglLahir;
	            private String kelamin;
	            private String hakKelas;
			}
			
			private ProvUmum provUmum;
			@Getter
			@Setter
			@NoArgsConstructor
			public class ProvUmum {
	            private String kdProvider;
	            private String nmProvider;
			}
			
			private ProvPerujuk provPerujuk;
			@Getter
			@Setter
			@NoArgsConstructor
			public class ProvPerujuk {
	            private String kdProviderPerujuk;
	            private String nmProviderPerujuk;
	            private String asalRujukan;
	            private String noRujukan;
	            private LocalDate tglLahir;
			}
			
			
		
	}

} 

