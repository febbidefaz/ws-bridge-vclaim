package com.generik.dev.vclaim.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value = "ICARE")
@Getter
@Setter
@NoArgsConstructor
public class ReqICareTo {
	@Id
	private long id;
	private String param;
	private Long kodedokter;
}
