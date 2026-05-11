package com.generik.dev.vclaim.entities;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value = "REQUESTRUJUKTO")
@Getter
@Setter
@NoArgsConstructor
public class ReqPerujukTo {
	@Id
	private long id;
	private String noSep;
	private LocalDate tglRujukan;
	private LocalDate tglRencanaKunjungan;
	private String ppkDirujuk;
	private String jnsPelayanan;
	private String catatan;
	private String diagRujukan;
	private String tipeRujukan;
	private String poliRujukan;
	@Column(value = "usr")
	private String user;
}
