package com.arturaraujo.encontroestadual.enums;

import java.util.Arrays;
import java.util.List;

import lombok.Getter;

public enum Status {

	VAZIO(""),
	VALIDADA("Sim"),
	AGUARADNDO_CONTATO("Aguardando Contato");
	
	private static final List<Status> LISTA = Arrays.asList(Status.values());
	
	@Getter
	private String string;

	Status(String string) {
		this.string = string;
	}
	
	public static Status getFromString(String string) {
		return LISTA.stream().filter(s -> s.getString().equals(string)).findFirst().get();
	}
	
}
