package org.idempierelbr.sped.icmsipi.util;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Texto da EFD ICMS/IPI, montado bloco a bloco.
 * <p>
 * Os encerramentos dos blocos (X990) e o bloco 9 saem da contagem das linhas que foram
 * realmente escritas, e não dos registros criados: um registro criado e descartado não
 * entra na conta.
 */
public class ArquivoEFD
{
	private final StringBuilder text = new StringBuilder();

	/** Quantidade de linhas por registro, na ordem do arquivo */
	private final Map<String, Integer> regs = new LinkedHashMap<String, Integer>();

	private int lines = 0;

	/**
	 * Acrescentar um bloco e o seu registro de encerramento
	 *
	 * @param bloco letra ou número do bloco
	 * @param content registros do bloco, do registro de abertura ao último antes do encerramento
	 */
	public void addBloco (String bloco, String content)
	{
		int first = lines;
		for (String line : content.split(RegSped.EOL))
			addLine(line);

		addReg(bloco + "990", lines - first + 1);
	}	//	addBloco

	/**
	 * Acrescentar o bloco 9 e o encerramento do arquivo
	 *
	 * @return texto completo do arquivo
	 */
	public String close ()
	{
		int first = lines;
		addReg("9001", "0");

		// Um registro 9900 por tipo de registro, inclusive para os três que ainda serão escritos
		Map<String, Integer> totals = new LinkedHashMap<String, Integer>(regs);
		totals.put("9900", regs.size() + 3);
		totals.put("9990", 1);
		totals.put("9999", 1);
		for (Map.Entry<String, Integer> total : totals.entrySet())
			addReg("9900", total.getKey(), total.getValue());

		// O 9999 não pertence ao bloco 9, mas entra na contagem dele (Guia Prático, registro 9990)
		addReg("9990", lines - first + 2);
		addReg("9999", lines + 1);

		return text.toString();
	}	//	close

	private void addReg (Object... fields)
	{
		StringBuilder line = new StringBuilder(RegSped.PIPE);
		for (Object field : fields)
			line.append(field).append(RegSped.PIPE);
		addLine(line.toString());
	}	//	addReg

	private void addLine (String line)
	{
		if (line.isEmpty())
			return;

		regs.merge(line.split("\\" + RegSped.PIPE)[1], 1, Integer::sum);
		text.append(line).append(RegSped.EOL);
		lines++;
	}	//	addLine
}	//	ArquivoEFD
