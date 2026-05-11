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
public class ListFaskes {
	private List<VCFaskes> faskes;
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	class VCFaskes {
		private String kode;
		private String nama;
	}	
}
