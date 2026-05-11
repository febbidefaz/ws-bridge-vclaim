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
public class ListDiagnosa {
	private List<VCDiagnosa> diagnosa;
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	class VCDiagnosa {
		private String kode;
		private String nama;
	}	
}
