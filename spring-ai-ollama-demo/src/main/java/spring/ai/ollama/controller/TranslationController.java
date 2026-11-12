package spring.ai.ollama.controller;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import spring.ai.ollama.service.DocxTranslationService;


@RestController
@RequestMapping("/trans")
public class TranslationController {
	private final Logger log = LoggerFactory.getLogger(TranslationController.class);
	
	private final DocxTranslationService docxTranslationService;
	
	
	public TranslationController(DocxTranslationService docxTranslationService) {
		this.docxTranslationService = docxTranslationService; 
	}
	
	@GetMapping("/tiis")
	public String transTiisPaper() throws Exception {
		this.log.debug("transTiisPaper");
		
		int seq = new Random().nextInt();
		
		final String inPath = "C:/Tmp/R1-KSII_TIIS_(Manuscript)_번역용.docx";
		final String outPath = "C:/Tmp/R1-KSII_TIIS_(Manuscript)_kr(" + seq + ").docx";
		final String lang = "한국어";
		
		try (FileInputStream in = new FileInputStream(inPath);
				FileOutputStream out = new FileOutputStream(outPath);) {
			// FIXME 실제 번역된 결과가 파일로 써지지 않고 공백이 남음.
			this.docxTranslationService.translateDocx(in, out, lang);
			
		}
		
		return "<h1>번역완료</h1>";
		
	}
	

}
