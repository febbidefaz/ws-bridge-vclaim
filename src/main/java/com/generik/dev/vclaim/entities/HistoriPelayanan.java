package com.generik.dev.vclaim.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value = "BPJSHISTORIPELAYANAN")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HistoriPelayanan {
	@Id
	private Long id;
	private String diagnosa;
	private String jnspelayanan;
	private String kelasrawat;
	private String namapeserta;
	private String nokartu;
	private String nosep;
	private String norujukan;
	private String poli;
	private String ppkpelayanan;
	private String tglplgsep;
	private String tglsep;
	private String flag;
	private String asuransi;
	private String politujsep;
	
}
