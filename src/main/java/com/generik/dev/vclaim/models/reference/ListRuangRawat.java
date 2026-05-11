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

public class ListRuangRawat {
	private List<VCRuangRawat> list;

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	class VCRuangRawat {
		private String kode;
		private String nama;
	}
}
