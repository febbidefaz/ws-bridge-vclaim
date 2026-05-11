package com.generik.dev.vclaim.models.reference;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ListRujIntern {
	private String count;
	private List<SepIntern> list;
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public static class SepIntern {
		private String tujuanrujuk;
		private String nmtujuanrujuk;
		private String nmpoliasal;
		private String tglrujukinternal;
		private String nosep;
		private String nosepref;
		private String ppkpelsep;
		private String nokapst;
		private String tglsep;
		private String nosurat;
		private String flaginternal;
		private String kdpoliasal;
		private String kdpolituj;
		private String kdpenunjang;
		private String nmpenunjang;
		private String diagppk;
		private String kddokter;
		private String nmdokter;
		private String flagprosedur;
		private String opsikonsul;
		private String flagsep;
		private String fuser;
		private String fdate;
		private String nmdiag;		
	}
}
