# Java project makefile
# Channing Bellamy
# Original implementation by Hussein Suleman on 5 April 2023
# Modified by Channing Bellamy on 17 August 2023

JAVAC=/usr/bin/javac
JAVA=/usr/bin/java
.SUFFIXES: .java .class
SRCDIR=src
BINDIR=bin

$(BINDIR)/%.class:$(SRCDIR)/%.java
	$(JAVAC) -d $(BINDIR)/ -cp $(BINDIR) -sourcepath $(SRCDIR) $<

CLASSES=AndreTheBarman.class Clubgoer.class ClubGrid.class \
ClubSimulation.class ClubView.class CounterDisplay.class \
GridBlock.class PeopleCounter.class PeopleLocation.class

CLASS_FILES=$(CLASSES:%.class=$(BINDIR)/%.class)

default: $(CLASS_FILES)

clean:
	rm $(BINDIR)/*.class
