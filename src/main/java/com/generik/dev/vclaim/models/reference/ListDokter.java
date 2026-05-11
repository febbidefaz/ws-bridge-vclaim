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

public class ListDokter {
	private List<VCDokter> list;

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	class VCDokter {
		private String kode;
		private String nama;
	}
	
}
