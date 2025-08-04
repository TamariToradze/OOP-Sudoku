import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.*;
import javax.swing.text.Document;

import java.awt.*;
import java.awt.event.*;


public class SudokuFrame extends JFrame {

	JTextArea src;
	JTextArea output;
	JButton button;
	JCheckBox checkBox;
	Box south;


	public SudokuFrame() {
		super("Sudoku Solver");
		setLayout(new BorderLayout(4, 4));
		src = new JTextArea(15, 20);
		output = new JTextArea(15, 20);
		output.setBorder(new TitledBorder("Solution"));
		south = Box.createHorizontalBox();
		button = new JButton("Check");
		south.add(button);
		checkBox = new JCheckBox("Auto Check");
		checkBox.setSelected(true);
		src.setBorder(new TitledBorder("Puzzle"));
		south.add(checkBox);
		super.add(src, BorderLayout.WEST);
		super.add(output, BorderLayout.EAST);
		super.add(south, BorderLayout.SOUTH);
		Document d = src.getDocument();
		d.addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				if(checkBox.isSelected()) helper();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				if(checkBox.isSelected()) helper();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				if(checkBox.isSelected()) helper();
			}
		});

		button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				helper();
			}
		});


		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		pack();
		setVisible(true);
	}

	public void helper(){
		String res = "";
		try{
			Sudoku puz = new Sudoku(src.getText());
			int count= puz.solve();
			if(count > 0) {
				res += puz.getSolutionText() + "\n";
				res += "solutions: " + count + "\n";
				res += "elapsed: " + puz.getElapsed();
			} else res = "No solution";
		}
		catch(Exception e){
			res = "Parsing problem";
		}
		output.setText(res);
	}
	public static void main(String[] args) {
		// GUI Look And Feel
		// Do this incantation at the start of main() to tell Swing
		// to use the GUI LookAndFeel of the native platform. It's ok
		// to ignore the exception.
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		} catch (Exception ignored) { }

		SudokuFrame frame = new SudokuFrame();

	}

}
