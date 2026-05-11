package com.generik.dev.vclaim.models.rujukan;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Rujuk {
	private String noKunjungan;
	private LocalDate tglKunjungan;
	private ProvPerujuk provPerujuk;
	private Peserta peserta;
	private Diagnosa diagnosa;
	private String keluhan;
	private PoliRujukan poliRujukan;
	private Pelayanan pelayanan;
	
	@Getter
	@Setter
	@NoArgsConstructor
	public class ProvPerujuk {
		private String kode;
		private String nama;
	}
	
	@Getter
	@Setter
	@NoArgsConstructor
	public class Peserta {
		private String noKartu;
		private String nik;
		private String nama;
		private String pisa;
		private String sex;
		private Mr mr;
		private LocalDate tglLahir;
		private String tglCetakKartu;	
		private String tglTAT;
		private String tglTMT;
		private StatusPeserta statusPeserta;    
		private ProvUmum provUmum;
		private JenisPeserta jenisPeserta;
		private PlafonKelas hakKelas;
		private Usia umur;	
		private Informasi informasi;
		private PxCob cob;
		
		@Getter
		@Setter
		@NoArgsConstructor
		public class Mr {
            private String noMR;
            private String noTelepon;			
		}
		@Getter
		@Setter
		@NoArgsConstructor
        public class StatusPeserta{
            private String kode;
            private String keterangan;
        }
		
		@Getter
		@Setter
		@NoArgsConstructor
		public class ProvUmum {
		    String kdProvider;
		    String nmProvider;
		}
		@Getter
		@Setter
		@NoArgsConstructor
		public class PlafonKelas {
			private String kode;
		    private String keterangan;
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
		public class PxCob {
		    private String nmAsuransi;
		    private String noAsuransi;
		    private String tglTMT;
		    private String tglTAT;
		}
		@Getter
		@Setter
		@NoArgsConstructor
		public class JenisPeserta {
		    private String kode;
		    private String keterangan;
		}
		@Getter
		@Setter
		@NoArgsConstructor
		public class Usia {
			private String umurSekarang;	
		    private String umurSaatPelayanan;
		}		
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
	public class PoliRujukan {
		private String kode;
		private String nama;
	}
	
	@Getter
	@Setter
	@NoArgsConstructor
	public class Pelayanan {
		private String kode;
		private String nama;	
	}
	
}
