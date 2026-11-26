package carcassonne.game.board.segment;

import carcassonne.game.board.Board;


public class MockSegmentPart extends SegmentPart {
        
        private boolean isComplete;

        public MockSegmentPart(boolean isComplete, boolean canReturnMeeple) {
            super("mock");
            this.isComplete = isComplete;
        }

        public boolean isComplete(Board board) {
            return this.isComplete;
        }

        @Override
        public int getPoints() {
            return 0; 
        }

        @Override
        public int getTotalPoints(Board board) {

            throw new UnsupportedOperationException("Unimplemented method 'getTotalPoints'");
        }

    }
