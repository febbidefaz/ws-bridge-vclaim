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

public class ListPoli {
	private List<VCPoli> poli;
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	class VCPoli {
		private String kode;
		private String nama;
	}	
}
