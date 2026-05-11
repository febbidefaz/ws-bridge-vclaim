package com.generik.dev.vclaim.entities;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value = "RESPONSERUJUKTO")
@Getter
@Setter
@NoArgsConstructor
public class RespPerujukTo {
	@Id
    private Long id ;       
	private String noRujukan;
	private LocalDate tglRujukan;
	private String jnsPelayanan;
	private String noSep;
	private String noKartu; 
	private String nama;
	private String ppkDirujuk;
	private String namaPpkDirujuk;	
	private Long appoId;
}
