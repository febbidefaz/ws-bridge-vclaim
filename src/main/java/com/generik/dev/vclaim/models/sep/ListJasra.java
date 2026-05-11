package com.generik.dev.vclaim.models.sep;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ListJasra {
	private List<JasaRaharja> jaminan;
	
	@Getter
	@Setter
	@NoArgsConstructor
	public class JasaRaharja {
	    private String noRegister;
	    private String noSep;
	    private String noSepAwal;
	    private String noSuratJaminan;
	    private String tglKejadian;
	    private String tglSep;      
	}
	
}
