package com.generik.dev.vclaim.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value = "BPJSPROPINSI")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Kabupaten {
	@Id
	private Long id;
	private String kode;
	private String nama;
}
