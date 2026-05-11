package com.generik.dev.vclaim.models.sep;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Penjamin {
	private String tglKejadian;
	private String keterangan;
	private SuplesiPx suplesi;
}
