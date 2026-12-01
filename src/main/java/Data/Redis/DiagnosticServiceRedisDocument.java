package Data.Redis;

    public class DiagnosticServiceRedisDocument extends ServiceRedisDocument {

        private boolean checkTires;
        private boolean checkFluids;
        private boolean checkBrake;

        public DiagnosticServiceRedisDocument() {
            super();
        }

        public boolean isCheckTires() {
            return checkTires;
        }

        public void setCheckTires(boolean checkTires) {
            this.checkTires = checkTires;
        }

        public boolean isCheckFluids() {
            return checkFluids;
        }

        public void setCheckFluids(boolean checkFluids) {
            this.checkFluids = checkFluids;
        }

        public boolean isCheckBrake() {
            return checkBrake;
        }

        public void setCheckBrake(boolean checkBrake) {
            this.checkBrake = checkBrake;
        }
}
