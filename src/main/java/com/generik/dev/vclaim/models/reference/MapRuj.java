package com.generik.dev.vclaim.models.reference;


import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class MapRuj {
	private String keluhan;
	private String noKunjungan;
	private LocalDate tglKunjungan;
}