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
public class ListKlasRawat {
	private List<VCKlasRawat> list;
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	class VCKlasRawat {
		private String kode;
		private String nama;
	}
}
