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
public class ListDiagPRB {
	private List<VCDiagPRB> list;
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	class VCDiagPRB {
		private String kode;
		private String nama;
	}	
}
