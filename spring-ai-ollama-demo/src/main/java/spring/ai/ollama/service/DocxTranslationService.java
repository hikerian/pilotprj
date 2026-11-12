package spring.ai.ollama.service;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;


@Service
public class DocxTranslationService {
	private final Logger log = LoggerFactory.getLogger(DocxTranslationService.class);
	
	private final ChatClient chatClient;
	
	public DocxTranslationService(ChatClient.Builder chatClientBuilder) {
		this.chatClient = chatClientBuilder
				.defaultSystem("당신은 전문 문서 번역가입니다. 주어진 텍스트의 어조와 전문 용어를 정확히 살려 번역하고, 부가적인 설명 없이 오직 번역된 결과만 출력하세요.")
				.build();
	}
	
	public void translateDocx(InputStream inputStream, OutputStream outputStream, String targetLang) throws Exception {
		this.log.debug("translateDocx");
		
		try(XWPFDocument document = new XWPFDocument(inputStream)) {
			
			// 1. 본문 일반 문단 번역
			for(XWPFParagraph para : document.getParagraphs()) {
				this.translateParagraph(para, targetLang);
			}
			
			// 2. 표(Table) 내부 텍스트 번역
			for(XWPFTable table : document.getTables()) {
				for(XWPFTableRow row : table.getRows()) {
					for(XWPFTableCell cell : row.getTableCells()) {
						for(XWPFParagraph para : cell.getParagraphs()) {
							this.translateParagraph(para, targetLang);
						}
					}
				}
			}
			
			// 3. 번역된 문서 출력 스트림에 쓰기
			document.write(outputStream);
		}
	}
	
	private void translateParagraph(XWPFParagraph para, String targetLang) {
		String originalText = para.getText();
		if(originalText == null || originalText.trim().isEmpty()) {
			return;
		}
		
		// Spring AI ChatClient를 통한 간결한 Ollama 호출
		String translatedText = this.chatClient.prompt()
				.user(u -> u.text("다음 원문을 문법에 맞는 자연스러운 {lang}로 번역해 주세요:\n\n{content}")
						.param("lang", targetLang)
						.param("content", originalText))
				.call()
				.content();
		
		this.log.debug("original: {} \ntranslated: {}", originalText, translatedText);
		if(translatedText != null) {
			this.replaceParagraphText(para, translatedText.trim());
		}
	}
	
	// 첫 번째 Run의 기본 서식(폰트, 크기 등)을 유지하며 텍스트 교체
	// FIXME: 번역은 지대로 되나 문장이 교체되지 않음!!!
	private void replaceParagraphText(XWPFParagraph para, String newText) {
		List<XWPFRun> runs = para.getRuns();
		if(runs == null || runs.isEmpty()) {
			para.createRun().setText(newText);
			return;
		}
		
		runs.get(0).setText(newText, 0);
		for(int i = 0; i < runs.size(); i++) {
			runs.get(i).setText("", 0);
		}
	}

}
